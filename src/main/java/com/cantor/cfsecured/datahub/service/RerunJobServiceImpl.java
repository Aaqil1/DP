package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.producer.Producer;
import org.aspectj.weaver.patterns.TypeVariablePatternList;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class RerunJobServiceImpl implements RerunJobService {

	private DataEventTaskService dataEventTaskService;

	private DataTemplateService dataTemplateService;

	private DataEventService dataEventService;

	private KafkaPublisherService kafkaPublisherService;

	private RestTemplateDetailsService restTemplateDetailsService;

	@Autowired
	public RerunJobServiceImpl(DataEventTaskService dataEventTaskService, DataTemplateService dataTemplateService,
			DataEventService dataEventService, KafkaPublisherService kafkaPublisherService,
			RestTemplateDetailsService restTemplateDetailsService) {
		
		this.dataEventTaskService = dataEventTaskService;
		this.dataTemplateService = dataTemplateService;
		this.dataEventService = dataEventService;
		this.kafkaPublisherService = kafkaPublisherService;
		this.restTemplateDetailsService = restTemplateDetailsService;

	}
	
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
		
		DataTemplate dataTemplate = dataTemplateService.getDataTemplateById(Integer.valueOf(templateId));
		
		if(dataTemplate != null) {
			
			log.info("Record getting Re-Published for eventID {} and TaskId {}", dataEventTask.getEventId(), dataEventTask.getTaskId());
			dataEventTask.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);
			dataEventTask.setStatusDescription("Re-Publishing the existing Recrod");
			dataEventTask.setLastModifiedTime(new Date(System.currentTimeMillis()));
			dataEventTaskService.save(dataEventTask);
			
			
			if( !Constants.DB_PROTOCOL.equals(dataTemplate.getDistributionType())
					&& !Constants.REST.equals(dataTemplate.getDistributionType()))  {
				String updatedJson = getUpdatedJson(dataEventTask, dataEventTask.getJsonMsg());
				kafkaPublisherService.sendMsgToKafka(producer,dataTemplate.getDistributionInfo(), updatedJson);
			}
			if(Constants.REST.equals(dataTemplate.getDistributionType())) {
				Integer eventId = (Integer)obj.get(DataPublisherConstants.JSON_EVENT_ID);
				
				DataEvent event  = dataEventService.findById(eventId);
				
				JSONObject params = new JSONObject(event.getParams());
				String pathVariables = (String)params.get(Constants.PATH_VARIABLES);
				
				List<String> variableList = Arrays.asList(pathVariables.split(","));
				
				final Map<String, Object> uriVariables = new HashMap<String, Object>();
				
				variableList.stream().forEach( list -> {
					uriVariables.put(list, obj.get(list));
				});
				
				restTemplateDetailsService.submitData(event.getParams(),
						dataTemplate.getDistributionInfo(), uriVariables, null);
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
