package com.cantor.cfsecured.datahub.service;

import java.time.LocalDate;
import java.util.List;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.utils.DateUtils;

@Component
public class CslAbfCopyEventHandler implements CslHandler {

	
	private DataEventService dataEventService;
	private DataEventDependencyService eventDependencyService;

	private static final String EOD = "EOD";

	@Autowired
	public CslAbfCopyEventHandler(DataEventService dataEventService,
			DataEventDependencyService eventDependencyService) {
		
		this.dataEventService = dataEventService;
		this.eventDependencyService = eventDependencyService;
	}
	
	@Override
	public DataEvent createSubType(List<DataEvent> dataEventList, DataTemplate template,
			DataEvent cslEventToBeProcessed) {
		
		DataEvent newEvent = null;
		
		if (DateUtils.isWeekEnd(cslEventToBeProcessed.getBusinessDate().toLocalDate())) {
			
			newEvent = createWeekendEvents(dataEventList, template.getTemplateName(), cslEventToBeProcessed, 1);
			
			newEvent = createWeekendEvents(dataEventList, template.getTemplateName(), cslEventToBeProcessed, 2);
		}

		
		return newEvent;

	}

	/**
	 * 
	 * @param dataEventList
	 * @param template
	 * @param cslEventToBeProcessed
	 * @param newEvent2
	 * @param day = 1 for Saturday, = 2 for Sunday
	 * @return
	 */
	public DataEvent createWeekendEvents(List<DataEvent> dataEventList, String template,
			DataEvent cslEventToBeProcessed, int day) {
		
		DataEvent newEvent = null;
		DataEvent newEvent2 = null;
		DataEvent newEvent3 = null;
		
		LocalDate nextBusinessDate = cslEventToBeProcessed.getBusinessDate().toLocalDate().plusDays(day);
		JsonObject jsonObject = JsonParser.parseString(cslEventToBeProcessed.getParams()).getAsJsonObject();
		String entity = jsonObject.has(DataPublisherConstants.ENTITY) ? jsonObject.get(DataPublisherConstants.ENTITY).getAsString() : null;
		
		if (!DateUtils.isStartofMonth(nextBusinessDate)) {
			newEvent = dataEventService.createCslDataEvent(template,
					nextBusinessDate, EOD, DataPublisherConstants.DB_STATUS_PENDING,
					cslEventToBeProcessed.getParams());
			createEventDependencyBasedOnPendingEvents(newEvent, dataEventList);
		} else {
			newEvent = dataEventService.createCslDataEvent(Constants.ABF_DEBIT, nextBusinessDate,
					EOD, DataPublisherConstants.DB_STATUS_PENDING, cslEventToBeProcessed.getParams());
			createEventDependencyBasedOnPendingEvents(newEvent, dataEventList);
			dataEventList.clear();
			dataEventList.add(newEvent);
			newEvent2 = dataEventService.createCslDataEvent(Constants.ABF_CREDIT, nextBusinessDate,
					EOD, DataPublisherConstants.DB_STATUS_PENDING, cslEventToBeProcessed.getParams());
			createEventDependencyBasedOnPendingEvents(newEvent2, dataEventList);

			if (DataPublisherConstants.CFE.equalsIgnoreCase(entity)) {
				newEvent3 = dataEventService.createCslDataEvent(Constants.SHORT_SALE_PROCEED, nextBusinessDate,
						EOD, DataPublisherConstants.DB_STATUS_PENDING, cslEventToBeProcessed.getParams());
			}

		}

		return (newEvent3 != null) ? newEvent3 : (newEvent2 != null ? newEvent2 : newEvent);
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
