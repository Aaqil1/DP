package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataEventParameters;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class CslShortSaleProceedEventHandler implements CslHandler{

	private DataEventService dataEventService;

	private DataEventDependencyService eventDependencyService;

	private static final String EOD = "EOD";

	@Autowired
	public CslShortSaleProceedEventHandler(DataEventService dataEventService,
                                           DataEventDependencyService eventDependencyService) {
		
		this.dataEventService = dataEventService;
		this.eventDependencyService = eventDependencyService;
				
	}
	
	public DataEvent createSubType(List<DataEvent> dataEventList , DataTemplate template, DataEvent cslEventToBeProcessed) {

		DataEventParameters parameters = ObjectMapperUtil.readValues(cslEventToBeProcessed.getParams(),
				DataEventParameters.class);
		if(!Constants.CFE.equalsIgnoreCase(parameters.getEntity())){
			return null;
		}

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
