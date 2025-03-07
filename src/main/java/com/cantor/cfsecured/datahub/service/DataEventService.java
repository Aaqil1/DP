package com.cantor.cfsecured.datahub.service;

import java.io.File;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;

import lombok.NonNull;

@Service
public interface DataEventService {
	
	DataEvent createDataEvent(File latestFile, DataTemplate dataTemplate);
	
	DataEvent createDataEvent(@NonNull String templateName, @NonNull LocalDate businessDate, String eventType, String params);

	DataEvent createCslDataEvent(@NonNull String templateName, @NonNull LocalDate businessDate, String eventType,
			String status, String params);
	
	DataEvent saveDataEvent(LocalDate businessDate, String eventType, String params,
			DataTemplate dataTemplate);

	List<DataEvent> getCslDataEventsByStatus(String status);

	List<DataEvent> getCslDataPendingEventsByStatus(String status);

	DataEvent findById(Integer id);

	void updateDataEvent(DataEvent event, String status, String message);

	void createDataEventTasks(int eventId);
	
	void createDataEventForDateRange(@NonNull Integer templateId,@NonNull String templateName,
			@NonNull LocalDate fromDate,@NonNull LocalDate toDate,String params);
	
	boolean checkIfProcessingForValidDate(Date date) ;
	
	List<DataEvent> getCslDataGroupPendingEventsByTemplateStatus(String status, List<Integer> templateIds);
	
	DataEvent save(DataEvent event);
	
	List<DataEvent> getEventProcessingStatus(Integer templateId, String fileName);
	
}
