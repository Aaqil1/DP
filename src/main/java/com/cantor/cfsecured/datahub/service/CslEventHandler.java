package com.cantor.cfsecured.datahub.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataTemplate;


@Component
public class CslEventHandler implements CslHandler{
	
	private DataEventService dataEventService;
	
	private DataEventDependencyService eventDependencyService;
	
	private static final String EOD = "EOD";
	
	@Autowired
	public CslEventHandler(DataEventService dataEventService,
			DataEventDependencyService eventDependencyService) {
		
		this.dataEventService = dataEventService;
		this.eventDependencyService = eventDependencyService;
				
	}
	
	public DataEvent createSubType(List<DataEvent> dataEventList , DataTemplate template, DataEvent cslEventToBeProcessed) {
		
		DataEvent newEvent = dataEventService.createCslDataEvent(template.getTemplateName(),
				cslEventToBeProcessed.getBusinessDate().toLocalDate(),EOD,
				DataPublisherConstants.DB_STATUS_PENDING, cslEventToBeProcessed.getParams());
		createEventDependencyBasedOnPendingEvents(newEvent, dataEventList);
	
		return newEvent;
		
	}
	
	private void createEventDependencyBasedOnPendingEvents(DataEvent event, List<DataEvent> dataEventList) {
		if (!dataEventList.isEmpty()) {
			List<DataEventDependency> dataEvents = eventDependencyService
					.getDataEventsByDependent(dataEventList.get(0).getEventId());
			if (dataEvents.isEmpty()) {
				eventDependencyService.createDataEventDependency(event.getEventId(), dataEventList.get(0).getEventId());
			} else {
				eventDependencyService.createDataEventDependency(event.getEventId(), dataEvents.get(0).getEventId());
			}
		}
	}
}
