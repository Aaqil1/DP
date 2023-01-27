package com.cantor.cfsecured.datahub.service;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.FinancialRatesRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.model.FinancingRates;
import com.cantor.cfsecured.datahub.utils.DateUtils;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;


@Component
public class CslAbfConfigEventHandler implements CslHandler {


	private DataEventService dataEventService;

	private DataEventDependencyService eventDependencyService;
	
	private FinancialRatesRepository financialRatesRepositery;
	
	private static final String EOD = "EOD";
	
	@Autowired
	public CslAbfConfigEventHandler( DataEventService dataEventService,
			DataEventDependencyService eventDependencyService,
			FinancialRatesRepository financialRatesRepositery) {
		
		this.dataEventService = dataEventService;
		this.eventDependencyService = eventDependencyService;
		this.financialRatesRepositery = financialRatesRepositery;
		
	}

	@Override
	public DataEvent createSubType(List<DataEvent> dataEventList, DataTemplate template,
			DataEvent cslEventToBeProcessed) {
		// TODO Auto-generated method stub
		List<DataEvent> sortDataEventList = dataEventList.stream().sorted(getComparatorForEventId())
				.collect(Collectors.toList());
		Date businessDate = cslEventToBeProcessed.getBusinessDate();
		List<FinancingRates> financialRates = financialRatesRepositery.getAbfConfigUpdateEOD(businessDate);
		
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
		
		financialRates.stream().forEach(financialRate -> {
			LocalDate startDate = LocalDate.parse(financialRate.getEffectiveStartDt().toString(), formatter);
			LocalDate endDate = LocalDate.parse(financialRate.getEffectiveEndDt().toString(), formatter);
			LocalDate secondBusinessdate = startDate.plusDays(1);
			boolean isStartWeekend = !DateUtils.isWeekDay(startDate);
			boolean isSecondbusinsStrtwknd = DayOfWeek.SUNDAY.equals(secondBusinessdate.getDayOfWeek());
			Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
			paramMap.put("accountNumber", financialRate.getAcctNbr());
			String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
			
			if ((startDate.isBefore(businessDate.toLocalDate()))
					&& (endDate.isAfter(businessDate.toLocalDate()) || endDate.isEqual(businessDate.toLocalDate()))) {
				
				List<LocalDate> dateRange = DateUtils.getDatesBetween(startDate,
						businessDate.toLocalDate().minusDays(1));
				
				dateRange.stream().forEach(date -> {
					boolean isStartDateWeekend = date.isEqual(startDate) && isStartWeekend;
					boolean isSecondDayWeekend = date.isEqual(secondBusinessdate) && isSecondbusinsStrtwknd;
					if (DateUtils.isWeekDay(date) || isStartDateWeekend || isSecondDayWeekend) {
						DataEvent newEvent = dataEventService.createCslDataEvent(Constants.ABF_DEBIT, date, EOD,
								DataPublisherConstants.DB_STATUS_PENDING, params);
						createEventDependencyBasedOnPendingEvents(newEvent, sortDataEventList);
						sortDataEventList.add(newEvent);

						if (Constants.GRADE_ID == financialRate.getGradeId().intValue()) {
							DataEvent newEvent2 = dataEventService.createCslDataEvent(Constants.ABF_CREDIT, date,
									EOD, DataPublisherConstants.DB_STATUS_PENDING, params);
							createEventDependencyBasedOnPendingEvents(newEvent2, sortDataEventList);
							sortDataEventList.add(newEvent2);
						}
						if (DateUtils.isWeekEnd(date)) {
							String templateName = "ABF_COPY";
							 createCopyEventforWeekend(date, params, sortDataEventList,
									templateName);
						}
					}
				});
			}
		});

		return  sortDataEventList.get(sortDataEventList.size() - 1) ;
	}

	private void createCopyEventforWeekend(LocalDate date, String params, List<DataEvent> sortDataEventList,
			String templateName) {
	
		Date nextBusinessDate = Date.valueOf(date.plusDays(1));
		createWeekEndEvents(params, sortDataEventList, templateName, nextBusinessDate);

		Date secondBusinessDate = Date.valueOf(date.plusDays(2));
		createWeekEndEvents(params, sortDataEventList, templateName, secondBusinessDate);
	}

	private void createWeekEndEvents(String params, List<DataEvent> sortDataEventList, String templateName,
			Date nextBusinessDate) {
		DataEvent newEvent;
		DataEvent newEvent2;
		if (!DateUtils.isStartofMonth(nextBusinessDate.toLocalDate())) {
			newEvent = dataEventService.createCslDataEvent(templateName, nextBusinessDate.toLocalDate(), EOD,
					DataPublisherConstants.DB_STATUS_PENDING, params);
			createEventDependencyBasedOnPendingEvents(newEvent, sortDataEventList);
			sortDataEventList.add(newEvent);
		} else {
			newEvent = dataEventService.createCslDataEvent(Constants.ABF_DEBIT, nextBusinessDate.toLocalDate(),
					EOD, DataPublisherConstants.DB_STATUS_PENDING, params);
			createEventDependencyBasedOnPendingEvents(newEvent, sortDataEventList);
			sortDataEventList.add(newEvent);
			newEvent2 = dataEventService.createCslDataEvent(Constants.ABF_CREDIT, nextBusinessDate.toLocalDate(),
					EOD, DataPublisherConstants.DB_STATUS_PENDING, params);
			createEventDependencyBasedOnPendingEvents(newEvent2, sortDataEventList);
			sortDataEventList.add(newEvent2);

		}
	}

	private Comparator<DataEvent> getComparatorForEventId() {
		Comparator<DataEvent> eventComparator = Comparator.comparing(DataEvent::getEventId);
		return eventComparator;
	}

	private void createEventDependencyBasedOnPendingEvents(DataEvent event, List<DataEvent> dataEventList) {
		if (!dataEventList.isEmpty()) {
			int size = dataEventList.size();
			List<DataEventDependency> dataEvents = eventDependencyService
					.getDataEventsByDependent(dataEventList.get(size - 1).getEventId());
			if (dataEvents.isEmpty()) {
				eventDependencyService.createDataEventDependency(event.getEventId(),
						dataEventList.get(size - 1).getEventId());
			} else {
				eventDependencyService.createDataEventDependency(event.getEventId(),
						dataEvents.get(size - 1).getEventId());
			}
		}
	}
}
