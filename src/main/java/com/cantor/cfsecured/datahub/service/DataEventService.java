package com.cantor.cfsecured.datahub.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.DataEvent;

import lombok.NonNull;

@Service
public interface DataEventService {
	DataEvent createDataEvent(@NonNull String templateName, @NonNull LocalDate businessDate, String eventType, String params);

	DataEvent createCslDataEvent(@NonNull String templateName, @NonNull LocalDate businessDate, String eventType,
			String status, String params);

	List<DataEvent> getCslDataEventsByStatus(String status);

	List<DataEvent> getCslDataPendingEventsByStatus(String status);

	DataEvent findById(Integer id);

	void updateDataEvent(DataEvent event, String status, String message);

	void createDataEventTasks(int eventId);
}
