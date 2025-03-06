package com.cantor.cfsecured.datahub.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.model.DataEventTask;

@Component
public class DataEventTaskServiceImpl implements DataEventTaskService {

	@Autowired
	private DataEventTaskRepository dataEventTaskRepository;
	
	@Override
	public List<DataEventTask> getAllReadyJobs() {
		return dataEventTaskRepository.findByStatus(DataPublisherConstants.DB_STATUS_READY);
	}

	@Override
	public List<DataEventTask> getAllPendingJobs() {
		return dataEventTaskRepository.findByStatus(DataPublisherConstants.DB_STATUS_PENDING);
	}

	@Override
	public DataEventTask save(DataEventTask task) {
		return dataEventTaskRepository.save(task);
	}


	public DataEventTask createDataEventTask(String jsonMsg, Integer eventId, String status) {

		DataEventTask task = new DataEventTask();
		task.setEventId(eventId);
		task.setJsonMsg(jsonMsg);
		task.setStatus(status);
		task.setStatusDescription(status);
		task.setLastModifiedBy(Constants.SYSTEM);
		task.setLastModifiedTime(new Date());
		task.setCreationTime(new Date());

		return save(task);
	}
	
	public DataEventTask createDataEventTask(Integer eventId, String jsonMsg, String status,
			String statusDescription) {
		DataEventTask dataEventTask = createDataEventTask(jsonMsg, eventId, status);
		dataEventTask.setStatusDescription(statusDescription);
	
		return dataEventTask;
	}
	
	
	@Override
	public Iterable<DataEventTask> saveTasks(List<DataEventTask> tasks) {
		return dataEventTaskRepository.saveAll(tasks);
	}

	@Override
	public DataEventTask updateDataEventTask(String newStatus, String statusMessage, Integer taskId,
			String currentStatus) {
		// TODO Auto-generated method stub
		return dataEventTaskRepository.updateDataEventTask(newStatus, statusMessage, taskId, currentStatus);
	}

}
