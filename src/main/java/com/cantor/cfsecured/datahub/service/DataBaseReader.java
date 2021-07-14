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

import javax.sql.DataSource;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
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

	@Autowired
	private CSLDataSourceRepository cslDataSourceRepository;

	@Autowired
	private DataEventRepository dataEventRepository;

	@Autowired
	private DataTemplateRepository dataTemplateRepository;

	@Autowired
	private FileProcessingService fileProcessingService;

	@Autowired
	private KafkaPublisherService kafkaPublisherService;
	
	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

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
			DataSource dataSource = this.createDataSource(cslDataServer);

			log.info("datasource type {} run command {}", cslDataSource.getSourceType(), cslDataSource.getRunCommand());

			int totalTasks = 0;

			try (Connection conn = dataSource.getConnection()) {
				ResultSet rs = null;
				switch (cslDataSource.getSourceType()) {
				case "sproc":
					String finalSql = this.replaceBusinessDate(cslDataSource.getRunCommand(), dataEvent.getBusinessDate());
					log.info("executing sql query {}", finalSql);
					CallableStatement callableStatement = conn.prepareCall(finalSql);
					// TODO set parameters
					rs = callableStatement.executeQuery();
					break;
				case "sql":
					String sqlQuery = new String(Files.readAllBytes(Paths.get(cslDataSource.getRunCommand())));
					sqlQuery = this.replaceBusinessDate(sqlQuery, dataEvent.getBusinessDate());
					log.info("executing sql query {}", sqlQuery);
					PreparedStatement preparedStatement = conn.prepareStatement(sqlQuery);
					// TODO set parameters
					rs = preparedStatement.executeQuery();
					break;
				default:
					throw new RuntimeException(
							"Unknown sourceType [" + cslDataSource.getSourceType() + "]. Must be sproc or sql.");
				}

				ResultSetMetaData rsmd = rs.getMetaData();
				int totalColumns = rsmd.getColumnCount();

				// create json from each row and publish to Kafka
				while (rs.next()) {
					JSONObject json = new JSONObject();
					for (int i = 1; i <= totalColumns; i++) {
						json.put(rsmd.getColumnName(i), rs.getObject(i));
					}
					// set meta data
					json.put(DataPublisherConstants.JSON_EVENT_ID, String.valueOf(dataEventId));
					json.put(DataPublisherConstants.JSON_TEMPLATE_ID, String.valueOf(dataTemplateId));
					json.put(DataPublisherConstants.JSON_BUSINESS_DATE, dataEvent.getBusinessDate());
					publishMessage(json, dataEvent, dataTemplate);
					totalTasks ++;
				}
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
	
	private String replaceBusinessDate(String sql, java.sql.Date businessDate) {
		if (sql != null && businessDate != null) {
			try {
				String busDate = DATE_FORMAT.format(businessDate);
				return sql.replaceAll("'<BusinessDate>'", "'" + busDate + "'")
						.replaceAll("<BusinessDate>", "'" + busDate + "'");
			} catch (Throwable th) {
				// ignore
			}
		}
		return sql;
	}

	private void publishMessage(JSONObject json, DataEvent dataEvent, DataTemplate dataTemplate) {
		DataEventTask dataEventTask = this.fileProcessingService.populateTemplateEventTask(dataEvent.getEventId(),
				json.toString(), DataPublisherConstants.DB_STATUS_PUBLISHED, "Publishing DB record");
		// set task id before publishing
		json.put(DataPublisherConstants.JSON_TASK_ID, String.valueOf(dataEventTask.getTaskId()));
		// publish to kafka
		this.kafkaPublisherService.sendMsgToKafka(dataTemplate.getDistributionInfo(), json.toString());
	}

	private DataSource createDataSource(CSLDataServer cslDataServer) {

		HikariConfig config = new HikariConfig();
		config.setJdbcUrl(cslDataServer.getServerURL());
		config.setDriverClassName(cslDataServer.getDriverClassName());
		String[] credentials = cslDataServer.getServerCredentials().split("/");
		config.setUsername(credentials[0].trim());
		config.setPassword(credentials[1].trim());
//	    config.setMinimumIdle(minimumIdle);
//	    config.setMaximumPoolSize(maximumPoolSize);
		// config.setConnectionTimeout(connectionTimeout);
		// config.setIdleTimeout(idleTimeout);
		// config.setLeakDetectionThreshold(60000);
		return new HikariDataSource(config);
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

}
