package com.cantor.cfsecured.datahub.service;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class LoggingServiceImpl implements LoggingService { 	

	@Override
	public void startLog(String templateName, Integer templateId, String businessDate, Integer dataEventId) {
		log.info("[" + templateName + " - TemplateId " + templateId + " - Processing For "
				+ businessDate + " - EventId " + dataEventId + "] - Start");
		
	}
	
	@Override
	public void displayLogs(String templateName, Integer templateId, String businessDate, Integer dataEventId, Integer recordNum) {
		log.info("[" + templateName + " - TemplateId " + templateId + " - Processing For "
				+ businessDate + " - EventId " + dataEventId + "] - " + recordNum + " tasks published successfully " );
	}

	@Override
	public void endLog(String templateName, Integer templateId, String businessDate, Integer dataEventId) {		
		log.info("[" + templateName + " - TemplateId " + templateId + " - Processing For "
				+ businessDate + " - EventId " + dataEventId + "] - End");
		
	}	
}
