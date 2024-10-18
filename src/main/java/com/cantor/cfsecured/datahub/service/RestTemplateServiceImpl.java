package com.cantor.cfsecured.datahub.service;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.producer.Producer;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventRepository;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.AccessTokenRequest;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RestTemplateServiceImpl implements RestTemplateReaderService {

	@Autowired
	private DataTemplateRepository dataTemplateRepository;

	@Autowired
	private DataEventRepository dataEventRepository;

	@Autowired
	private DataEventTaskRepository dataEventTaskRepository;

	@Autowired
	private KafkaPublisherService kafkaPublisherService;

	@Autowired
	private RestTemplateDetailsService restTemplateDetailsService;

	@Autowired
	private ApplicationContext applicationContext;
	
	@Autowired
	private RestLoginService restLoginService;
	
	@Autowired
	private LoggingService loggingService;

	public RestApiResults getFileProcessingClass(String bean) {
		return (RestApiResults) applicationContext.getBean(bean);
	}

	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

	@SuppressWarnings({ "unchecked" })
	@Override
	public void processRestEvents(DataEvent dataEvent) {
		Integer recordCount = 0;

		log.info("processing Rest data event id {}", dataEvent.getEventId());
		long startTime = System.currentTimeMillis();

		// update data event status to PROCESSING
		dataEvent.setStatus(DataPublisherConstants.DB_STATUS_PROCESSING);
		dataEvent.setStatusDescription(" Getting the REST API values ");
		dataEvent.setLastModifiedTime(new Date());
		dataEvent.setLastModifiedBy("SYSTEM");
		dataEvent = this.dataEventRepository.save(dataEvent);

		// get data template
		final Integer dataTemplateId = dataEvent.getTemplateId();
		DataTemplate dataTemplate = this.dataTemplateRepository.findById(dataTemplateId)
				.orElseThrow(() -> new RuntimeException("DataTemplate not found with id " + dataTemplateId));
		List<DataEventTask> dataEventTaskList = new ArrayList<DataEventTask>();

		String status = null;
		String statusDescription = null;
		try {

			String businessDate = DATE_FORMAT.format(dataEvent.getBusinessDate());
		
			List<Object> objArrList = Collections.emptyList();
			String token = null;
			AccessTokenRequest request = checkIfTokenRequired(dataEvent.getParams());
			if(request != null && Boolean.TRUE.equals(request.getTokenRequired())) {
				token = restLoginService.login(request);
			}
			// calling RestTemplate
			final HttpHeaders headerParams = new HttpHeaders();

			if(StringUtils.isNotEmpty(token)) {
				headerParams.set("Authorization", "Bearer "+token);
			}
			if(request != null && Constants.SOURCE_SYSTEM_PARAM_VALUE_FX_RATES.equals(request.getUserName())) {
				headerParams.set(Constants.SOURCE_SYSTEM_PARAM, request.getUserName());
				headerParams.set(Constants.API_TOKEN_PARAM, request.getPassword());
				headerParams.set(HttpHeaders.ACCEPT_ENCODING, Constants.GZIP_ACCEPT_ENCODING);
			}
			Object apiResults = restTemplateDetailsService.findDetails(dataEvent.getParams(),
					dataTemplate.getSourcePath(), businessDate, headerParams);

			// checks the type of returned Object from api, if list processing further or
			// routing to interface class
			if (apiResults != null) {

				RestApiResults handler = this.getFileProcessingClass(dataTemplate.getServiceConfig());
				objArrList = (List<Object>) handler.getRestApiResults(dataTemplate.getTemplateId(), apiResults,
						businessDate, dataEvent);
				log.info("size of objects Recieved in form of List " + objArrList.size());

			}
			// processing the api results
			if (objArrList.size() > 0) {
				loggingService.startLog(dataTemplate.getTemplateName(), dataTemplate.getTemplateId(), businessDate,
						dataEvent.getEventId());

				for (Object obj : objArrList) {

					status = DataPublisherConstants.DB_STATUS_PUBLISHED;
					statusDescription = "Valid record found as required fields are Present";
					if (dataEvent.getEventId() != null && dataTemplateId != null) {
						recordCount++;
						if (recordCount % 100 == 0)
							loggingService.displayLogs(dataTemplate.getTemplateName(), dataTemplate.getTemplateId(),
									businessDate, dataEvent.getEventId(), recordCount);
						DataEventTask dataEventTask = createDataEventTask(dataEvent.getEventId(), obj, status,
								statusDescription);
						dataEventTaskList.add(dataEventTask);
					} else {
						throw new RuntimeException(
								"task creation not done as mandatory parameters missed in passed Json "
										+ dataEvent.getEventId());
					}
				}
			} else {
				log.info("No records get from Rest API for Template Name" + dataTemplate.getTemplateName()
						+ " with size of" + objArrList.size());
			}

			// publishing to kafka and dataeventtask creation
			if (dataEventTaskList.size() > 0) {

				Iterable<DataEventTask> dataEventTaskListInserted = dataEventTaskRepository.saveAll(dataEventTaskList);
				log.info(" Publishing the content to  KAFKA after getting result from API {} ",
						(System.currentTimeMillis() - startTime));

				if (!Constants.DB_PROTOCOL.equals(dataTemplate.getDistributionType())
						&& !Constants.REST.equals(dataTemplate.getDistributionType())) {

					Producer<String, String> producer = kafkaPublisherService.initialize();
					StreamSupport.stream(dataEventTaskListInserted.spliterator(), Boolean.FALSE)
							.forEach(dataEventTask -> {
								String updatedJson = getUpdatedJson(dataEventTask, dataEventTask.getJsonMsg());
								kafkaPublisherService.sendMsgToKafka(producer, dataTemplate.getDistributionInfo(),
										updatedJson);
								dataEventTask.setStatusDescription("Valid Record - Published");
								dataEventTask.setLastModifiedTime(new Date(System.currentTimeMillis()));
								dataEventTaskRepository.save(dataEventTask);

							});

					kafkaPublisherService.flushData(producer);
					kafkaPublisherService.closeProducer(producer);

				}

				// updating dataevent status
				dataEvent.setStatusDescription("Got REST API Results " + dataTemplate.getSourceName()
						+ " and TemplatedId " + dataTemplate.getTemplateId() + " tasks published");
				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_COMPLETED);

			} else {
				log.info("No Records to process");
				dataEvent.setStatusDescription(" 0/0 tasks completed  " + dataTemplate.getSourceName()
						+ " and TemplatedId " + dataTemplate.getTemplateId());

				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);

			}
			loggingService.endLog(dataTemplate.getTemplateName(), dataTemplate.getTemplateId(), businessDate,
					dataEvent.getEventId());
			
		} catch (Exception e) {
			dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
			String description = e.getMessage();
			if (description != null && description.length() > 150) {
				dataEvent.setStatusDescription(description.substring(0, 150));
			} else {
				dataEvent.setStatusDescription(description);
			}
			log.error(" Error in processing {} event due to {} ", dataEvent, e);
		}

		finally {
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

			log.info("finished processing Rest data event {}", dataEvent);
		}

	}

	private AccessTokenRequest checkIfTokenRequired(String params) {
		
		AccessTokenRequest request = null;
		if(params !=null ) {
			try {
				Map<String, Object> map = new ObjectMapper().readValue(params, LinkedHashMap.class);
				if(map.get("tokenRequired") != null ) {
					request = new AccessTokenRequest();
					log.info("token required {}", map.get("tokenRequired"));
					request.setTokenRequired((map.get("tokenRequired") instanceof Boolean && ((Boolean) map.get("tokenRequired"))) ? Boolean.TRUE : Boolean.FALSE);
					request.setPassword((String) map.get("password"));
					request.setUserName((String) map.get("userName"));
					request.setSignInUrl((String) map.get("signInUrl"));
					request.setHttpMethod(HttpMethod.valueOf((String) map.get("HttpMethod")));
				}
				
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return request;
	}

	private DataEventTask createDataEventTask(Integer eventId, Object obj, String status, String statusDescription) {
		DataEventTask dataEventTask = new DataEventTask();
		dataEventTask.setEventId(eventId);
		dataEventTask.setJsonMsg(obj.toString());
		dataEventTask.setStatus(status);
		dataEventTask.setStatusDescription(statusDescription);
		dataEventTask.setCreationTime(new Date(System.currentTimeMillis()));
		dataEventTask.setLastModifiedTime(new Date(System.currentTimeMillis()));
		dataEventTask.setLastModifiedBy("SYSTEM");
		return dataEventTask;
	}

	private String getUpdatedJson(DataEventTask dataEventTask, String jsonMsg) {
		JSONObject obj = null;
		if (jsonMsg.contains("=")) {
			String jsonMsgFomatted = jsonMsg.replace("=", ":");
			obj = new JSONObject(jsonMsgFomatted);
		} else {
			obj = new JSONObject(jsonMsg);
		}

		try {
			obj.put(DataPublisherConstants.JSON_EVENT_ID, String.valueOf(dataEventTask.getEventId()));
			obj.put(DataPublisherConstants.JSON_TASK_ID, String.valueOf(dataEventTask.getTaskId()));
		} catch (JSONException ex) {
			log.error("Exception while generationg JSON String ");
			ex.printStackTrace();
		}

		return obj.toString();
	}

}
