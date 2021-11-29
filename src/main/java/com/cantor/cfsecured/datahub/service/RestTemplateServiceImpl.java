package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import org.apache.kafka.clients.producer.Producer;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.controller.RestTemplateController;
import com.cantor.cfsecured.datahub.dao.BuisnessDateRepository;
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
	private BuisnessDateRepository buisnessDateRepository;

	@Autowired
	private RestTemplateController restTemplateController;


	public static final int TASK_TEMPLATE = 54;

	@SuppressWarnings({ "unchecked", "unlikely-arg-type" })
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
			java.sql.Date businessDate = new java.sql.Date( dataEvent.getBusinessDate().getTime());
			//buisnessDateRepository.findByActiveNd("Y");
			System.out.println(" business Date from DB " + businessDate);

			// only for benchmarkrates

			if (dataTemplate.getTemplateId().equals(TASK_TEMPLATE)) {
				Map<Integer, Object> resultMap = (Map<Integer, Object>) restTemplateController.findDetailsUsingGET(
						businessDate, dataTemplate.getServiceConfig(), dataTemplate.getSourcePath());

				Map<Integer, Object> ratesMap = (Map<Integer, Object>) resultMap.get("rates");

				if (ratesMap.size() > 0) {
					log.info("Got Records from Rest API for template id " + TASK_TEMPLATE + " with size of"
							+ ratesMap.size());
					for (Map.Entry<Integer, Object> obj : ratesMap.entrySet()) {
						// code to populated the record with status=Processed
						status = DataPublisherConstants.DB_STATUS_PENDING;
						statusDescription = "Valid record found as required fields are Present";
						DataEventTask dataEventTask = createDataEventTask(dataEventId, obj.getValue(), status,
								statusDescription);
						dataEventTaskList.add(dataEventTask);
					}
				} else {
					log.info("No records get from Rest API for Template id" + TASK_TEMPLATE + " with size of"
							+ ratesMap.size());
				}

			}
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
								dataEventTask = updateDataEventTask(dataEventId);
								if (dataEventTask != null) {
									dataEventTaskRepository.save(dataEventTask);
								}
							});

					kafkaPublisherService.flushData(producer);
					log.info("Flush all data on the topic ");
					kafkaPublisherService.closeProducer(producer);

				}

				dataEvent.setStatusDescription("Got REST API Results " + dataTemplate.getSourceName()
						+ " and TemplatedId " + dataTemplate.getTemplateId() + " tasks published");
				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);

			} else {
				log.info("No Records to process");
				dataEvent.setStatusDescription(" 0/0 tasks completed  " + dataTemplate.getSourceName()
						+ " and TemplatedId " + dataTemplate.getTemplateId());

				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);

			}
		} catch (Exception e) {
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

	private DataEventTask updateDataEventTask(Integer eventId) {
		DataEventTask dataEventTask = null;
		List<DataEventTask> eventIdPresent = dataEventTaskRepository.findByEventId(eventId);
		if (eventIdPresent.size() > 0) {
			for (DataEventTask task : eventIdPresent) {
				task = new DataEventTask();
				task.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);
				task.setStatusDescription("Valid Record - Published");
				task.setLastModifiedTime(new Date(System.currentTimeMillis()));
			}
		} else {
			log.info("No status update for Dataevent task");

		}

		return dataEventTask;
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
