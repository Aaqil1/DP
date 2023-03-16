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


	public DataEventTask createDataEventTask(String text, Integer eventId, String status) {

		DataEventTask task = new DataEventTask();
		task.setEventId(eventId);
		task.setJsonMsg(text);
		task.setStatus(status);
		task.setStatusDescription(status);
		task.setLastModifiedBy(Constants.SYSTEM);
		task.setLastModifiedTime(new Date());
		task.setCreationTime(new Date());

		return save(task);
	}
	

}
