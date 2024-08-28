package com.cantor.cfsecured.datahub.service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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
public class TaxlotsBaseCopyHandler implements CslHandler {

	
	private DataEventService dataEventService;
	private DataEventDependencyService eventDependencyService;
	private StgGenTaxlotsRepository taxlotsRepository;

	public static final String GEN_TAXLOTS_DAILY_LOAD = "Gen_Taxlots_daily_Load";

	@Autowired
	public TaxlotsBaseCopyHandler(DataEventService dataEventService,
			DataEventDependencyService eventDependencyService,
			StgGenTaxlotsRepository taxlotsRepository) {
		
		this.dataEventService = dataEventService;
		this.eventDependencyService = eventDependencyService;
		this.taxlotsRepository = taxlotsRepository;
	
	}
	
	@Override
	public DataEvent createSubType(List<DataEvent> dataEventList, DataTemplate template,
			DataEvent cslEventToBeProcessed) {

	
		try {

			DataEventParameters parameters = ObjectMapperUtil.readValues(cslEventToBeProcessed.getParams(),
					DataEventParameters.class);
			
			LocalDate startDate = LocalDate.of(2021, 01, 01);
		
			List<StgGenTaxlots> genTaxlots = taxlotsRepository.findAllBaseGenTaxlots(parameters.getAccountNumber(),
					parameters.getProductId());
		
			if (!genTaxlots.isEmpty()) {
			  Set<Date> dateRange =	genTaxlots.stream().map(gen -> gen.getTradeDate()).collect(Collectors.toSet());
			  
			  List<Date> dateList = new ArrayList<Date>(dateRange);
			  
			  Collections.sort(dateList, (a,b)->a.toLocalDate().compareTo(b.toLocalDate()));
			  int range = dateList.size();
			  
			  IntStream.range(0, range).forEach(i ->{
				  
				  int index = i;
				  
				  LocalDate fromDate = dateList.get(index).toLocalDate();
				
				  
				  if (index == 0 & startDate.compareTo(fromDate) < 0) {
					  parameters.setFromDate(startDate);
					  parameters.setToDate(fromDate.minusDays(1));
					  
					  DataEvent newEvent = dataEventService.createCslDataEvent(GEN_TAXLOTS_DAILY_LOAD,
								startDate,  DataPublisherConstants.EVENT_TYPE_EOD, DataPublisherConstants.DB_STATUS_PENDING,
								ObjectMapperUtil.writeToJson(parameters) );
						createEventDependencyBasedOnPendingEvents(newEvent, dataEventList);
						dataEventList.add(newEvent);
				  }
				  
				  parameters.setFromDate(fromDate);
				  parameters.setToDate(fromDate);
				  
				  if(index+1 < range) {
					  LocalDate toDate = dateList.get(index+1).toLocalDate();
					  
					  Period period = Period.between(fromDate, toDate);
					  if(period.getDays()>1) {
						  parameters.setToDate(toDate.minusDays(1));
					  }
				  }
				  
				  DataEvent newEvent = dataEventService.createCslDataEvent(GEN_TAXLOTS_DAILY_LOAD,
							fromDate,  DataPublisherConstants.EVENT_TYPE_EOD, DataPublisherConstants.DB_STATUS_PENDING,
							ObjectMapperUtil.writeToJson(parameters) );
					createEventDependencyBasedOnPendingEvents(newEvent, dataEventList);
					dataEventList.add(newEvent);
			  });
			  
			  

				
			}
		} catch (Exception e) {
			log.info(" Error in gen Taxlots data fetch  ");
		}

		return dataEventList!=null && dataEventList.size()>0 ? dataEventList.get(dataEventList.size()-1) : null;

	}


	private void createEventDependencyBasedOnPendingEvents(DataEvent event, List<DataEvent> dataEventList) {
		if (!dataEventList.isEmpty()) {
			int size = dataEventList.size();
			List<DataEventDependency> dataEvents = eventDependencyService
					.getDataEventsByDependent(dataEventList.get(size-1).getEventId());
			if (dataEvents.isEmpty()) {
				eventDependencyService.createDataEventDependency(event.getEventId(), dataEventList.get(size-1).getEventId());
			} else {
				
				eventDependencyService.createDataEventDependency(event.getEventId(), dataEvents.get(size-1).getEventId());
			}
		}
	}

}
