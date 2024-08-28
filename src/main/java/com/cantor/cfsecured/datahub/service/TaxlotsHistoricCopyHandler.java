package com.cantor.cfsecured.datahub.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.StgGenTaxlotsRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataEventParameters;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.pbtrade.model.StgGenTaxlots;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TaxlotsHistoricCopyHandler implements CslHandler {

	
	private DataEventService dataEventService;
	private DataEventDependencyService eventDependencyService;
	private StgGenTaxlotsRepository taxlotsRepository;

	
	public static final String TAXLOTS_HISTORIC_LOAD = "Taxlots_Historic_Load";

	@Autowired
	public TaxlotsHistoricCopyHandler(DataEventService dataEventService,
			DataEventDependencyService eventDependencyService,
			StgGenTaxlotsRepository taxlotsRepository) {
		
		this.dataEventService = dataEventService;
		this.eventDependencyService = eventDependencyService;
		this.taxlotsRepository = taxlotsRepository;
		
	}
	
	@Override
	public DataEvent createSubType(List<DataEvent> dataEventList, DataTemplate template,
			DataEvent cslEventToBeProcessed) {

		DataEvent newEvent = null;
		LocalDate baseDate = LocalDate.of(2020, 12, 31);

		try {

			DataEventParameters parameters = ObjectMapperUtil.readValues(cslEventToBeProcessed.getParams(),
					DataEventParameters.class);
			parameters.setFromDate(baseDate);
			parameters.setToDate(baseDate);
		
		
			List<StgGenTaxlots> genTaxlots = taxlotsRepository.findAllHistoricGenTaxlots(parameters.getAccountNumber(),
					parameters.getProductId());
		
			if (!genTaxlots.isEmpty()) {

				
				newEvent = dataEventService.createCslDataEvent(TAXLOTS_HISTORIC_LOAD,
						baseDate, DataPublisherConstants.EVENT_TYPE_EOD, DataPublisherConstants.DB_STATUS_PENDING,
						ObjectMapperUtil.writeToJson(parameters));
				createEventDependencyBasedOnPendingEvents(newEvent, dataEventList);
				dataEventList.add(newEvent);
			}
		} catch (Exception e) {
			log.info(" Error in gen Taxlots data fetch  ");
		}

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
