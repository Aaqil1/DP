package com.cantor.cfsecured.datahub.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.apache.kafka.clients.producer.Producer;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventRepository;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;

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

	
	public RestApiResults getFileProcessingClass(String bean) {
		return (RestApiResults) applicationContext.getBean(bean);
	}

	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

	@SuppressWarnings({ "unchecked" })
	@Override
	public void processRestEvents(Integer dataEventId) {

		log.info("processing Rest data event id {}", dataEventId);
		long startTime = System.currentTimeMillis();

		DataEvent dataEvent = this.dataEventRepository.findById(dataEventId)
				.orElseThrow(() -> new RuntimeException("DataEvent not found with id " + dataEventId));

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
			log.info(" business Date " + businessDate);

			List<Object> objArrList = Collections.emptyList();
			// calling RestTemplate
			Object apiResults = restTemplateDetailsService.findDetails(dataEvent.getParams(),
					dataTemplate.getSourcePath(), businessDate);

			// checks the type of returned Object from api, if list processing further or routing to interface class
			if (apiResults != null && apiResults instanceof List<?>) {
				log.info("size of objects Recieved in form of List " + objArrList.size());
				objArrList = (List<Object>) apiResults;

			} else {
				RestApiResults handler = this.getFileProcessingClass(dataTemplate.getServiceConfig());
				objArrList = (List<Object>) handler.getRestApiResults(dataTemplate.getTemplateName(), apiResults,
						businessDate);
				log.info("size of objects Recieved is not in form of List" + objArrList.size());

			}

			// processing the api results
			if (objArrList.size() > 0) {

				log.info("Got from Rest API for Template id" + dataTemplate.getTemplateName() + " with size of"
						+ objArrList.size());
				for (Object obj : objArrList) {

					status = DataPublisherConstants.DB_STATUS_PENDING;
					statusDescription = "Valid record found as required fields are Present";

					DataEventTask dataEventTask = createDataEventTask(dataEventId, obj, status, statusDescription);
					dataEventTaskList.add(dataEventTask);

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

				if (!Constants.DB_PROTOCOL.equals(dataTemplate.getDistributionType())) {

					Producer<String, String> producer = kafkaPublisherService.initialize();
					StreamSupport.stream(dataEventTaskListInserted.spliterator(), Boolean.FALSE)
							.forEach(dataEventTask -> {
								String updatedJson = getUpdatedJson(dataEventTask, dataEventTask.getJsonMsg());
								kafkaPublisherService.sendMsgToKafka(producer, dataTemplate.getDistributionInfo(),
										updatedJson);
								dataEventTask.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);
								dataEventTask.setStatusDescription("Valid Record - Published");
								dataEventTask.setLastModifiedTime(new Date(System.currentTimeMillis()));
								dataEventTaskRepository.save(dataEventTask);

							});

					kafkaPublisherService.flushData(producer);
					log.info("Flush all data on the topic ");
					kafkaPublisherService.closeProducer(producer);

				}

				// updating dataevent status
				List<DataEventTask> taskStatusList = new ArrayList<DataEventTask>();
				List<DataEventTask> eventIdPresent = dataEventTaskRepository.findByEventId(dataEvent.getEventId());
				taskStatusList = eventIdPresent.stream()
						.filter(l -> l.getStatus().equals(DataPublisherConstants.DB_STATUS_PUBLISHED))
						.collect(Collectors.toList());

				if (taskStatusList.size() == eventIdPresent.size()) {
					dataEvent.setStatusDescription("Got REST API Results " + dataTemplate.getSourceName()
							+ " and TemplatedId " + dataTemplate.getTemplateId() + " tasks published");
					dataEvent.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);
				} else {
					log.info("One of the Tasks is not published");
					dataEvent.setStatusDescription("One of the Tasks is not published " + dataTemplate.getSourceName()
							+ " and TemplatedId " + dataTemplate.getTemplateId());
					dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
				}

			} else {
				log.info("No Records to process");
				dataEvent.setStatusDescription(" 0/0 tasks completed  " + dataTemplate.getSourceName()
						+ " and TemplatedId " + dataTemplate.getTemplateId());

				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);

			}
		} catch (

		Exception e) {
			dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
			String description = e.getMessage();
			if (description != null && description.length() > 150) {
				dataEvent.setStatusDescription(description.substring(0, 150));
			} else {
				dataEvent.setStatusDescription(description);
			}
			e.printStackTrace();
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

		log.info("JSON to Publish  -> {}", obj.toString());

		return obj.toString();
	}

}
