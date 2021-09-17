package com.cantor.cfsecured.datahub.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.kafka.clients.producer.Producer;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.pbtrade.dao.FctTradeRepository;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class PendingJobServiceImpl implements PendingJobService {

	@Autowired
	private DataEventTaskService dataEventTaskService;
	
	@Autowired
	private DataTemplateRepository dataTemplateRepository;
	
	@Autowired
	private DataEventTaskRepository dataEventTaskRepository;
	
	@Autowired
	private FctTradeRepository fctTradeRepository;
	
	@Autowired
	private KafkaPublisherService kafkaPublisherService;
	
	@Override
	public void processAllPendingRecords() {
		log.info("Entering the method processAllPendingRecords ");
		
		List<DataEventTask> pendingRecords = dataEventTaskService.getAllPendingJobs();
		log.info("Number of pendingRecords records found for Processing are "+pendingRecords.size());
		
		if(pendingRecords.size() > 0) {
			Producer<String, String> producer = kafkaPublisherService.initialize();
			pendingRecords.stream().forEach(dataEventTask -> {processMessage(producer, dataEventTask);});	
			
			kafkaPublisherService.flushData(producer);
			log.info("Flush all data on the topic ");
			kafkaPublisherService.closeProducer(producer);
		}
		
		
		log.info("Exiting the method processAllPendingRecords ");

	}
	
	private void processMessage(Producer<String, String> producer, DataEventTask dataEventTask) {
		
		JSONObject obj = new JSONObject(dataEventTask.getJsonMsg());
		String templateId = (String)obj.get(DataPublisherConstants.JSON_TEMPLATE_ID);
		log.info("TemplateId for Pending record is {}", templateId);
		Optional<DataTemplate> optionalTemplate = dataTemplateRepository.findById(Integer.valueOf(templateId));
		DataTemplate dataTemplate = null;
		if(optionalTemplate.isPresent()) {
			dataTemplate = optionalTemplate.get();
		}
		
		if(dataTemplate != null) {
			log.info("Pending Record getting processed for eventID {} and TaskId {}", dataEventTask.getEventId(), dataEventTask.getTaskId());
			if("Trade".equalsIgnoreCase(dataTemplate.getTemplateType())) {
				boolean isTradeExist = checkIfTradeExist(obj);
				if(isTradeExist) {
					
					String updatedJson = getUpdatedJson(dataEventTask, dataEventTask.getJsonMsg());
					kafkaPublisherService.sendMsgToKafka(producer, dataTemplate.getDistributionInfo(), updatedJson);
					
					dataEventTask.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);
					dataEventTask.setStatusDescription("Changing the status from Pending to Published");
					dataEventTask.setLastModifiedTime(new Date(System.currentTimeMillis()));
					dataEventTaskRepository.save(dataEventTask);
					
				} else {
					log.info("Trade does not exist for given evetnId {} and taskId {}", dataEventTask.getEventId(), dataEventTask.getTaskId());
				}
			} else {
				log.info("this is not a Activity type transaction so Ignoring the same");
			}
			
		} else {
			log.info("No DataTemplate found for given templateId {}", templateId );
		}
	}
	
	private boolean checkIfTradeExist(JSONObject jsonObj) {
		
		Long tradeId = (Long) fctTradeRepository.existTradeId(jsonObj.getString("FirmNbr"), jsonObj.getString("TranNbr"),
				jsonObj.getString("AcctNbr"), jsonObj.getString("Currency"), jsonObj.getString("SettleFullDate"),
				jsonObj.getString("TradeFullDate"), jsonObj.getString("Market"), jsonObj.getString("AcctType"));
		
		if(tradeId != null && tradeId.longValue() != 0) {
			return true;
		} else {
			return false;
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
