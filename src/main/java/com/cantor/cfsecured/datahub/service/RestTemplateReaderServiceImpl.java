package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
public class RestTemplateReaderServiceImpl implements RestTemplateReaderService {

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

	@Autowired
	private DataTemplateService dataTemplateService;

	public static final int TASK_TEMPLATE = 54;
	public static final String REST_JOB = "REST";

	@SuppressWarnings({ "unchecked", "unlikely-arg-type" })
	@Override
	public void processRestTemplateTasks() {
		String businessDate = buisnessDateRepository.findByActiveNd("Y");
		System.out.println(" business Date from DB " + businessDate);

//		DataTemplate dataTemplate = dataTemplateRepository.findById(TASK_TEMPLATE)
//				.orElseThrow(() -> new RuntimeException("DataTemplate not found with id "));

		Iterable<DataTemplate> dataTemplates = dataTemplateService.getAllDataTemplates();
		Iterator<DataTemplate> itr = dataTemplates.iterator();

		Set<DataTemplate> restTempSet = new HashSet<>();
		DataTemplate tempObj = null;
		while (itr.hasNext()) {
			tempObj = itr.next();
			if ("REST".equals(tempObj.getTemplateType())) {
				restTempSet.add(tempObj);
			}
		}

		log.info("size of rest URL Templates Recieved " + restTempSet.size());

		long startTime = System.currentTimeMillis();
		long endTime = 0;
		for (DataTemplate dataTemplate : restTempSet) {
			DataEvent dataEvent = new DataEvent();
			dataEvent.setTemplateId(dataTemplate.getTemplateId());
			dataEvent.setFileName(dataTemplate.getSourceName());
			dataEvent.setStatus(DataPublisherConstants.DB_STATUS_PROCESSING);
			dataEvent.setStatusDescription(" Getting the REST API values " + dataTemplate.getSourceName()
					+ " and TemplatedId " + dataTemplate.getTemplateId());
			dataEvent.setBusinessDate(getBusinessDate());
			dataEvent.setCreationTime(new Date(System.currentTimeMillis()));
			dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
			dataEvent.setLastModifiedBy("SYSTEM");
			dataEvent.setEventType("EOD");

			DataEvent persistedObj = save(dataEvent);

			List<DataEventTask> dataEventTaskList = new ArrayList<DataEventTask>();

			String status = null;
			String statusDescription = null;

			try {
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
							DataEventTask dataEventTask = createDataEventTask(persistedObj.getEventId(), obj.getValue(),
									status, statusDescription);
							dataEventTaskList.add(dataEventTask);
						}
					} else {
						log.info("No records get from Rest API for Template id" + TASK_TEMPLATE + " with size of"
								+ ratesMap.size());
					}

				}
				// else -- need to improve the logic for resttemplate call for each Template

				if (dataEventTaskList.size() > 0) {
					Iterable<DataEventTask> dataEventTaskListInserted = dataEventTaskRepository
							.saveAll(dataEventTaskList);
					log.info(" Publishing the content to  KAFKA after getting result from API {} ",
							(System.currentTimeMillis() - startTime));

					if (!Constants.DB_PROTOCOL.equals(dataTemplate.getDistributionType())) {

						Producer<String, String> producer = kafkaPublisherService.initialize();
						StreamSupport.stream(dataEventTaskListInserted.spliterator(), Boolean.FALSE)
								.forEach(dataEventTask -> {
									String updatedJson = getUpdatedJson(dataEventTask, dataEventTask.getJsonMsg());
									kafkaPublisherService.sendMsgToKafka(producer, dataTemplate.getDistributionInfo(),
											updatedJson);
									dataEventTask = updateDataEventTask(persistedObj.getEventId());
									if(dataEventTask!=null) {
									dataEventTaskRepository.save(dataEventTask);
									}
								});

						kafkaPublisherService.flushData(producer);
						log.info("Flush all data on the topic ");
						kafkaPublisherService.closeProducer(producer);

					}

					dataEvent.setStatusDescription("Got REST API Results " + dataTemplate.getSourceName()
							+ " and TemplatedId " + dataTemplate.getTemplateId());
					dataEvent.setStatus(DataPublisherConstants.DB_STATUS_COMPLETED);
					endTime = System.currentTimeMillis();
					dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
					dataEvent.setTimeTotal(endTime - startTime);
					save(dataEvent);

				} else {
					log.info("No Records to process");
					dataEvent.setStatusDescription("File reading is Failed  " + dataTemplate.getSourceName()
							+ " and TemplatedId " + dataTemplate.getTemplateId());
					endTime = System.currentTimeMillis();
					dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
					dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
					dataEvent.setTimeTotal(endTime - startTime);
					save(dataEvent);
				}
			} catch (Exception e) {
				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
				String description = e.getMessage();
				if (description != null && description.length() > 150) {
					dataEvent.setStatusDescription(description.substring(0, 150));
				} else {
					dataEvent.setStatusDescription(description);
				}
				endTime = System.currentTimeMillis();
				dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
				dataEvent.setTimeTotal(endTime - startTime);
				save(dataEvent);
				e.printStackTrace();

			}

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

	public DataEvent save(DataEvent dataEvent) {
		DataEvent persistedObj = dataEventRepository.save(dataEvent);
		return persistedObj;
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

	private java.sql.Date getBusinessDate() {
		Calendar cal = Calendar.getInstance();
		log.debug("business Date {}", new java.sql.Date(cal.getTimeInMillis()));
		return new java.sql.Date(cal.getTimeInMillis());
	}

	@Override
	public void processRestEvents(Integer dataEventId) {
		// TODO Auto-generated method stub
		
	}

}
