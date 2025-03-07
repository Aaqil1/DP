package com.cantor.cfsecured.datahub.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.DataEventTask;

@Service
public interface DataEventTaskService {

	List<DataEventTask> getAllReadyJobs();
	
	List<DataEventTask> getAllPendingJobs();
	
	DataEventTask save(DataEventTask task);
	
	DataEventTask createDataEventTask(String text, Integer eventId, String status);
	
	DataEventTask createDataEventTask(Integer eventId, String jsonMsg, String status,
			String statusDescription);
	
	Iterable<DataEventTask> saveTasks(List<DataEventTask> tasks);
	
	DataEventTask  updateDataEventTask (String newStatus, String statusMessage, Integer taskId, String currentStatus);
}
