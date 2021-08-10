package com.cantor.cfsecured.datahub.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.kafka.clients.producer.Producer;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class RerunJobServiceImpl implements RerunJobService {

	@Autowired
	private DataEventTaskService dataEventTaskService;
	
	@Autowired
	private DataTemplateRepository dataTemplateRepository;
	
	@Autowired
	private DataEventTaskRepository dataEventTaskRepository;
	
	@Autowired
	private KafkaPublisherService kafkaPublisherService;
	
	@Override
	public void processAllReadyRecords() {
		log.info("Entering the method processAllReadyRecords ");
		
		List<DataEventTask> readyRecords = dataEventTaskService.getAllReadyJobs();
		log.info("Number of records found for Reprocessing are "+readyRecords.size());
		
		if(readyRecords.size() > 0) {
			Producer<String, String> producer = kafkaPublisherService.initialize();
			readyRecords.stream().forEach(dataEventTask -> {publishMessage(producer,dataEventTask);});	
			kafkaPublisherService.closeProducer(producer);
		}
		
		log.info("Exiting the method processAllReadyRecords ");
	}
	
	private void publishMessage(Producer<String, String> producer,DataEventTask dataEventTask) {
		JSONObject obj = new JSONObject(dataEventTask.getJsonMsg());
		String templateId = (String)obj.get(DataPublisherConstants.JSON_TEMPLATE_ID);
		log.info("TemplateId for re-run record is {}", templateId);
		Optional<DataTemplate> optionalTemplate = dataTemplateRepository.findById(Integer.valueOf(templateId));
		DataTemplate dataTemplate = null;
		if(optionalTemplate.isPresent()) {
			dataTemplate = optionalTemplate.get();
		}
		if(dataTemplate != null) {
			log.info("Record getting Re-Published for eventID {} and TaskId {}", dataEventTask.getEventId(), dataEventTask.getTaskId());
			dataEventTask.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);
			dataEventTask.setStatusDescription("Re-Publishing the existing Recrod");
			dataEventTask.setLastModifiedTime(new Date(System.currentTimeMillis()));
			dataEventTaskRepository.save(dataEventTask);
			
			if(!Constants.DB_PROTOCOL.equals(dataTemplate.getDistributionType())) {
				String updatedJson = getUpdatedJson(dataEventTask, dataEventTask.getJsonMsg());
				kafkaPublisherService.sendMsgToKafka(producer,dataTemplate.getDistributionInfo(), updatedJson);
			}
			
		} else {
			log.info("No DataTemplate found for given templateId {}", templateId );
		}
	}
	
	private String getUpdatedJson(DataEventTask dataEventTask, String jsonMsg) {
		log.info("Entering method getUpdatedJson ");
		JSONObject obj = new JSONObject(jsonMsg);
		try {
			obj.put(DataPublisherConstants.JSON_EVENT_ID, String.valueOf(dataEventTask.getEventId()));
			obj.put(DataPublisherConstants.JSON_TASK_ID, String.valueOf(dataEventTask.getTaskId()));
		} catch (JSONException ex) {
			log.error("Exception while generationg JSON String ");
			ex.printStackTrace();
		}

		log.info("JSON to Publish  -> {}", obj.toString());
		log.info("Exiting method getUpdatedJson ");
		return obj.toString();
	}
	
	
}
