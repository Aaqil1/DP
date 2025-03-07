package com.cantor.cfsecured.datahub.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.jms.Message;
import javax.jms.TextMessage;

import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import com.google.gson.JsonArray;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public  class BaseJMSResponseHandler {
	
	
	private DataEventService dataEventService;

	private DataEventTaskServiceImpl dataTaskServiceImpl;

	private DataTemplateService dataTemplateService;

	private RestTemplateDetailsService restTemplateDetailsService;
	
	
	@Autowired
	public BaseJMSResponseHandler(DataEventService dataEventService, DataEventTaskServiceImpl dataTaskServiceImpl,
			DataTemplateService dataTemplateService,
			RestTemplateDetailsService restTemplateDetailsService) {

		this.dataEventService = dataEventService;
		this.dataTaskServiceImpl = dataTaskServiceImpl;
		this.dataTemplateService = dataTemplateService;
		this.restTemplateDetailsService = restTemplateDetailsService;

	}
	
	public void processMessgae(Message message, String template) throws Exception {
		
		if (message != null && message instanceof TextMessage) {

			String text = ((TextMessage) message).getText();
			log.info("TextMessage received: {} ", text);
			
			Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
			paramMap.put(Constants.PATH_VARIABLES, DataPublisherConstants.JSON_EVENT_ID);

			String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
			DataTemplate dataTemplate = dataTemplateService.findDataTemplateByName(template);

			DataEvent event = dataEventService.saveDataEvent(LocalDate.now(),
					DataPublisherConstants.EVENT_TYPE_INTRA, params, dataTemplate);
			
			System.out.println(event.toString());
			
			dataTaskServiceImpl.createDataEventTask(text,
					event.getEventId(),
					DataPublisherConstants.DB_STATUS_PUBLISHED);
			
			
			
			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PUBLISHED,
					DataPublisherConstants.DB_STATUS_PUBLISHED);

			final Map<String, Object> uriVariables = new HashMap<String, Object>();
			uriVariables.put(DataPublisherConstants.JSON_EVENT_ID, event.getEventId());
			
			restTemplateDetailsService.submitData(event.getParams(),
					dataTemplate.getDistributionInfo(), uriVariables, null);
		}

	}
		
		
		private String getUpdatedJson(String jsonMsg, Integer dataTemplate, Integer dataEvent) {
			log.info("Entering method getUpdatedJson {}",jsonMsg);
			JSONObject obj = new JSONObject(jsonMsg);
			try {
				obj.put(DataPublisherConstants.JSON_TEMPLATE_ID, String.valueOf(dataTemplate));
				obj.put(DataPublisherConstants.JSON_EVENT_ID, dataEvent);
					
			} catch (JSONException ex) {
				JsonArray arrray = new JsonArray();
			//	array.
				log.error("Exception while generationg JSON String ");
				ex.printStackTrace();
			}
			System.out.println();
			return obj.toString();
		}

}
