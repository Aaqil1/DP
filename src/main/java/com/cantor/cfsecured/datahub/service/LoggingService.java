package com.cantor.cfsecured.datahub.service;

public interface LoggingService {	

	void displayLogs(String templateName, Integer templateId, String businessDate, Integer dataEventId, Integer recordNum);

	void startLog(String templateName, Integer templateId, String businessDate, Integer dataEventId);

	void endLog(String templateName, Integer templateId, String businessDate, Integer dataEventId);

}
