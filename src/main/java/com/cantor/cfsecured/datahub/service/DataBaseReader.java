package com.cantor.cfsecured.datahub.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Hashtable;
import java.util.Map;

import javax.sql.DataSource;

import lombok.Synchronized;
import org.apache.kafka.clients.producer.Producer;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.CSLDataSourceRepository;
import com.cantor.cfsecured.datahub.dao.DataEventRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.CSLDataServer;
import com.cantor.cfsecured.datahub.model.CSLDataSource;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class DataBaseReader extends IDataReader {

	
	private CSLDataSourceRepository cslDataSourceRepository;

	private DataEventRepository dataEventRepository;

	private DataTemplateRepository dataTemplateRepository;

	private DataEventTaskService dataEventTaskService;

	private KafkaPublisherService kafkaPublisherService;
	
	@Value("${datasource.minimumIdle}")
	private int minimumIdle;
	
	@Value("${datasource.maximumPoolSize}")
	private int maximumPoolSize;
	
	@Value("${datasource.connectionTimeout}")
	private int connectionTimeout;	
	
	@Value("${datasource.idleTimeout}")
	private int idleTimeout;

	private Map<String,DataSource> poolServersMap;
	private Map<String,Integer> poolCountMap;

	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
	
	
	@Autowired
	public DataBaseReader(CSLDataSourceRepository cslDataSourceRepository,
			DataEventRepository dataEventRepository,
			DataTemplateRepository dataTemplateRepository,
			DataEventTaskService dataEventTaskService,
			KafkaPublisherService kafkaPublisherService) {
		
		this.cslDataSourceRepository = cslDataSourceRepository;
		this.dataEventRepository = dataEventRepository;
		this.dataTemplateRepository = dataTemplateRepository;
		this.dataEventTaskService = dataEventTaskService;
		this.kafkaPublisherService = kafkaPublisherService;
		log.info("CSL DataBaseReader ConnectionPool constrctuor initialized!!!");
		poolServersMap = new Hashtable<String,DataSource>();
		poolCountMap = new Hashtable<String,Integer>();
		
	}

	@Override
	public void processFile(DataTemplate dataTemplate, File fileName) {

	}

	public void process(int dataEventId) {
		log.info("processing db data event id {}", dataEventId);
		long startTime = System.currentTimeMillis();

		DataEvent dataEvent = this.dataEventRepository.findById(dataEventId)
				.orElseThrow(() -> new RuntimeException("DataEvent not found with id " + dataEventId));
		try {
			// update data event status to PROCESSING
			dataEvent.setStatus(DataPublisherConstants.DB_STATUS_PROCESSING);
			dataEvent.setStatusDescription("DB reading in progress");
			dataEvent.setLastModifiedTime(new Date());
			dataEvent.setLastModifiedBy("SYSTEM");
			dataEvent = this.dataEventRepository.save(dataEvent);

			// get data template
			final Integer dataTemplateId = dataEvent.getTemplateId();
			DataTemplate dataTemplate = this.dataTemplateRepository.findById(dataTemplateId)
					.orElseThrow(() -> new RuntimeException("DataTemplate not found with id " + dataTemplateId));

			CSLDataSource cslDataSource = this.cslDataSourceRepository.findByName(dataTemplate.getSourceName());
			CSLDataServer cslDataServer = cslDataSource.getSourceServer();

			log.info("datasource type {} run command {}", cslDataSource.getSourceType(), cslDataSource.getRunCommand());

			int totalTasks = 0;
			ResultSet rs = null;
			Connection conn = null;
			CallableStatement callableStatement = null;
			PreparedStatement preparedStatement = null;

			try {
				
				conn = getConnection(cslDataServer);
				
				switch (cslDataSource.getSourceType()) {
				case "sproc":
					String finalSql = this.replaceParams(cslDataSource.getRunCommand(), dataEvent.getBusinessDate(), dataEvent.getParams());
					log.info("executing sql query {}", finalSql);
					callableStatement = conn.prepareCall(finalSql);
					rs = callableStatement.executeQuery();
					break;
				case "sql":
					String sqlQuery = new String(Files.readAllBytes(Paths.get(cslDataSource.getRunCommand())));
					sqlQuery = this.replaceParams(sqlQuery, dataEvent.getBusinessDate(), dataEvent.getParams());
					log.info("executing sql query {}", sqlQuery);
					preparedStatement = conn.prepareStatement(sqlQuery);
					rs = preparedStatement.executeQuery();
					break;
				default:
					throw new RuntimeException(
							"Unknown sourceType [" + cslDataSource.getSourceType() + "]. Must be sproc or sql.");
				}

				ResultSetMetaData rsmd = rs.getMetaData(); 
				int totalColumns = rsmd.getColumnCount();

				// create json from each row and publish to Kafka
				Producer<String, String> producer = kafkaPublisherService.initialize(); 
				boolean isRecordsPresent = Boolean.FALSE;
				while (rs.next()) {
					JSONObject json = new JSONObject();
					for (int i = 1; i <= totalColumns; i++) {
						json.put(rsmd.getColumnName(i), rs.getObject(i));
					}
					// set meta data
					json.put(DataPublisherConstants.JSON_EVENT_ID, String.valueOf(dataEventId));
					json.put(DataPublisherConstants.JSON_TEMPLATE_ID, String.valueOf(dataTemplateId));
					json.put(DataPublisherConstants.JSON_BUSINESS_DATE, dataEvent.getBusinessDate());
					publishMessage(producer, json, dataEvent, dataTemplate);
					totalTasks ++;
					isRecordsPresent = Boolean.TRUE;
				}
				if(isRecordsPresent) {
					kafkaPublisherService.flushData(producer);			
				}
				kafkaPublisherService.closeProducer(producer);
				
			}finally {

				if(rs != null ) {
					rs.close();
				}
				if(callableStatement != null) {
					callableStatement.close();
				}
				if( preparedStatement != null) {
					preparedStatement.close();
				}
			

				closeConnection(conn, cslDataServer.getServerName());
			}

			if (totalTasks > 0) {
				// update status to Published
				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);
				dataEvent.setStatusDescription(totalTasks + " tasks published");
			} else {
				// no tasks to publish
				// update status to Completed
				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_COMPLETED);
				dataEvent.setStatusDescription("0/0 tasks completed");
			}
		} catch (Throwable th) {
			th.printStackTrace();
			log.error("Error occured while processing database data event " + dataEvent, th);
			// update status to failed
			dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
			dataEvent.setStatusDescription(this.getExceptionMessage(th, 150));
		} finally {
			if (dataEvent.getStatus() == null || dataEvent.getStatus().trim().length() == 0) {
				// this case cannot occur
				// set as failed
				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
				dataEvent.setStatusDescription("Status could not be determined");
			}
			// save data event
			dataEvent.setLastModifiedTime(new Date());
			dataEvent.setTimeTotal(System.currentTimeMillis() - startTime);
			dataEvent.setLastModifiedBy("SYSTEM");
			dataEvent = this.dataEventRepository.save(dataEvent);

			log.info("finished processing db data event {}", dataEvent);
		}
	}
	
	private String replaceParams(String sql, java.sql.Date businessDate, String params) {
		log.info("replacing params - business date {} and {}", businessDate, params);
		if (sql != null && businessDate != null) {
			if (params == null || params.trim().length() == 0) {
				// no params specified
				// replace only business date
				String busDate = DATE_FORMAT.format(businessDate);
				return sql.replaceAll("'<BusinessDate>'", "'" + busDate + "'")
						.replaceAll("<BusinessDate>", "'" + busDate + "'");
			} else {
				// params are specified, replace those
				JSONObject json = new JSONObject(params);
				if (!json.has("BusinessDate")) {
					// params does not have BusinessDate, use the provided one
					// add business date
					json.put("BusinessDate", DATE_FORMAT.format(businessDate));
				}
				for (String key : json.keySet()) {
					Object value = json.get(key);
					boolean needsSingleQuotes = needsSingleQuotes(value);
					String strVal = String.valueOf(value);
					if (strVal.length() > 0) {
						if (needsSingleQuotes) {
							strVal = "'" + strVal + "'";
						}
						log.info("replacing param {} with {}", key, strVal);
						if (needsSingleQuotes) {
							sql = sql.replaceAll("'<" + key + ">'", strVal)
									.replaceAll("<" + key + ">", strVal);
						} else {
							sql = sql.replaceAll("<" + key + ">", strVal);
						}
					}
				}
			}
		}
		return sql;
	}
	
	private boolean needsSingleQuotes(Object obj) {
		if (obj == null || obj instanceof Number) {
			return false;
		} else {
			return true;
		}
	}

	private void publishMessage(Producer<String, String> producer, JSONObject json, DataEvent dataEvent, DataTemplate dataTemplate) {
		DataEventTask dataEventTask = dataEventTaskService.createDataEventTask(dataEvent.getEventId(),
				json.toString(), DataPublisherConstants.DB_STATUS_PUBLISHED, "Publishing DB record");
		// set task id before publishing
		json.put(DataPublisherConstants.JSON_TASK_ID, String.valueOf(dataEventTask.getTaskId()));
		// publish to kafka
		this.kafkaPublisherService.sendMsgToKafka(producer, dataTemplate.getDistributionInfo(), json.toString());
	}

	@Synchronized
	private DataSource createDataSource(CSLDataServer cslDataServer) {
		DataSource ds = poolServersMap.get(cslDataServer.getServerName()) ;
		if ( ds == null ) {
			HikariConfig config = new HikariConfig();
			String[] credentials=cslDataServer.getServerCredentials().split("/");
			config.setJdbcUrl(cslDataServer.getServerURL());
			config.setDriverClassName(cslDataServer.getDriverClassName());
			config.setUsername(credentials[0].trim());
			config.setPassword(credentials[1].trim());
			config.setMinimumIdle(minimumIdle);
			config.setMaximumPoolSize(maximumPoolSize);
			config.setConnectionTimeout(connectionTimeout);
			config.setIdleTimeout(idleTimeout);;
			ds = new HikariDataSource(config);
			poolServersMap.put(cslDataServer.getServerName(), ds);
			poolCountMap.put(cslDataServer.getServerName(), 0) ;
		}
		return ds ;
	}

	private String getExceptionMessage(Throwable th, int maxLen) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 3 && th != null; i++) {
			if (sb.length() > 0) {
				sb.append(" | ");
			}
			sb.append(th.getClass().getName()).append(':').append(th.getMessage());
			th = th.getCause();
		}
		String str = sb.toString();
		// shorten the string by using short forms for known exceptions
		str = str.replaceAll("RuntimeException", "RTE").replaceAll("NullPointerException", "NPE");
		if (maxLen > 0 && str.length() > maxLen) {
			return str.substring(0, maxLen);
		} else {
			return str;
		}
	}

	public Connection getConnection(CSLDataServer dataServer) {
		Connection con = null ;
		try {
			DataSource ds = poolServersMap.get(dataServer.getServerName()) ;
			if ( ds == null )
				ds=this.createDataSource(dataServer) ;
			int poolCountVal=poolCountMap.get(dataServer.getServerName());
			poolCountMap.put(dataServer.getServerName(),++poolCountVal) ;
			con = ds.getConnection() ;
			log.info( "CSLConnectionPool_getConnection() Conneciton Pool Count: " + poolCountMap.get(dataServer.getServerName()));
		}
		catch(Exception ex ) {
			log.info("Exception while getting connection {}", ex);
		}
		return con ;
	}

	public void closeConnection(Connection con, String dataServerName) {
		try {
			if (con != null )
				con.close();
			int poolCountVal  = poolCountMap.get(dataServerName) ;
			poolCountMap.put(dataServerName, --poolCountVal) ;
			log.info( "CslConnectionPool_closeConnection() Conneciton Pool Count: " + poolCountMap.get(dataServerName));
		}
		catch(Exception ex ) {
			log.info("Exception while closing connection {}",ex);
		}
	}

}
