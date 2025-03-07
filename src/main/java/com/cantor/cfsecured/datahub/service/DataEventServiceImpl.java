package com.cantor.cfsecured.datahub.service;

import java.io.File;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.BuisnessDateRepository;
import com.cantor.cfsecured.datahub.dao.DataEventRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.utils.DateUtils;

import lombok.NonNull;

@Component
public class DataEventServiceImpl implements DataEventService {

	@Autowired
	private DataEventRepository dataEventRepository;

	@Autowired
	private DataTemplateService dataTemplateService;
	
	@Autowired
	private BuisnessDateRepository businessDateRepository;
	
	
	public static final String DATE_FORMAT_CALENDAR = "yyyy-MM-dd";
	
	
	
	@Override
	public DataEvent createDataEvent(File latestFile, DataTemplate dataTemplate) {
		DataEvent dataEvent = new DataEvent();
		dataEvent.setTemplateId(dataTemplate.getTemplateId());
		dataEvent.setFileName(latestFile.getName());
		dataEvent.setStatus(DataPublisherConstants.DB_STATUS_PROCESSING);
		dataEvent.setStatusDescription("File reading is in progress for fileName " + latestFile.getName()
				+ " and TemplatedId " + dataTemplate.getTemplateId());
		//dataEvent.setBusinessDate(new java.sql.Date(System.currentTimeMillis()));
		dataEvent.setCreationTime(new Date(System.currentTimeMillis()));
		dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
		dataEvent.setLastModifiedBy("SYSTEM");
			
		return  dataEvent;
	}


	@Override
	public DataEvent createDataEvent(@NonNull String templateName,
			@NonNull LocalDate businessDate, String eventType, String params) {
	
		DataTemplate dataTemplate = this.dataTemplateService.findDataTemplateByName(templateName);
		
		
		return saveDataEvent(businessDate, eventType, params, dataTemplate);
		
	}


	public DataEvent saveDataEvent(LocalDate businessDate, String eventType, String params,
			DataTemplate dataTemplate) {
		
	
		DataEvent dataEvent = getDataEvent(businessDate, eventType, params, dataTemplate);
		return this.dataEventRepository.save(dataEvent);
	}


	private DataEvent getDataEvent(LocalDate businessDate, String eventType, String params, DataTemplate dataTemplate) {
		
		if (eventType == null) {
			eventType = Constants.EOD ;
		}
		
		DataEvent dataEvent = new DataEvent();
		dataEvent.setTemplateId(dataTemplate.getTemplateId());
		dataEvent.setBusinessDate(Date.valueOf(businessDate));
		dataEvent.setFileName(dataTemplate.getTemplateName());
		dataEvent.setCreationTime(new java.util.Date());
		dataEvent.setLastModifiedTime(new java.util.Date());
		dataEvent.setEventType(eventType);
		dataEvent.setLastModifiedBy(Constants.SYSTEM);
		dataEvent.setParams(params);
		dataEvent.setStatus(DataPublisherConstants.DB_STATUS_READY);
		dataEvent.setStatusDescription(Constants.TRIGGERED);
		
		
		return dataEvent;
	}

	@Override
	public DataEvent createCslDataEvent(@NonNull String templateName, @NonNull LocalDate businessDate, String eventType,
			String status, String params) {
		if (eventType == null) {
			eventType = "EOD";
		}
		DataTemplate dataTemplate = this.dataTemplateService.findDataTemplateByName(templateName);
		DataEvent dataEvent = getDataEvent(businessDate, eventType, params, dataTemplate);
		dataEvent.setStatus(status);
		dataEvent.setStatusDescription(DataPublisherConstants.DB_STATUS_PENDING);
		return this.dataEventRepository.save(dataEvent);
	}

	@Override
	public List<DataEvent> getCslDataEventsByStatus(String status) {
		return dataEventRepository.getCslDataEventsByStatus(status);
	}

	@Override
	public List<DataEvent> getCslDataPendingEventsByStatus(String status) {

		return dataEventRepository.getCslDataPendingEventsByStatus(status);
	}

	@Override
	public DataEvent findById(Integer id) {

		return dataEventRepository.findById(id).orElse(null);
	}

	public void updateDataEvent(DataEvent event, String status, String message) {
		event.setStatus(status);
		event.setStatusDescription(message);
		event.setLastModifiedTime(new java.util.Date());
		event.setLastModifiedBy(Constants.SYSTEM);
		dataEventRepository.save(event);
	}

	@Override
	public void createDataEventTasks(int eventId) {
		dataEventRepository.createDataEventTasks(eventId);

	}

	@Override
	public void createDataEventForDateRange(Integer templateId,String templateName,
			LocalDate fromDate, LocalDate toDate,String params) {
		
		 dataEventRepository.createDataEventForDateRange( templateId, templateName, 
				 params, fromDate,  toDate);
	}

	@Override
	public boolean checkIfProcessingForValidDate(java.util.Date date) {
		
		boolean isValidDate = Boolean.TRUE;
		
		String currentDate = businessDateRepository.findByActiveNd(Constants.ACTIVE_FLAG);
		String businessDate = businessDateRepository
				.getPreviousDate(currentDate);
		
		java.util.Date previousDate = DateUtils.getFormattedDate(businessDate, DATE_FORMAT_CALENDAR);
		
		if(date.compareTo(previousDate) <0 ) {
			isValidDate = Boolean.FALSE;
		}
		
		
		return isValidDate;
	}


	@Override
	public List<DataEvent> getCslDataGroupPendingEventsByTemplateStatus(String status, List<Integer> templateIds) {
		// TODO Auto-generated method stub
		return dataEventRepository.getCslDataGroupPendingEventsByTemplateStatus(status, templateIds);
	}


	@Override
	public DataEvent save(DataEvent event) {
		// TODO Auto-generated method stub
		return dataEventRepository.save(event);
		
	}


	@Override
	public List<DataEvent> getEventProcessingStatus(Integer templateId, String fileName) {
		// TODO Auto-generated method stub
		return dataEventRepository.getFileProcessingStatus( templateId,  fileName);
		
	}


}
