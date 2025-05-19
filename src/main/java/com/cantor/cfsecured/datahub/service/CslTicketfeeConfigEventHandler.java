package com.cantor.cfsecured.datahub.service;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections4.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.BillingRatesRepository;
import com.cantor.cfsecured.datahub.model.BillingRates;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.utils.DateUtils;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CslTicketfeeConfigEventHandler implements CslHandler {

	private DataEventService dataEventService;

	private DataEventDependencyService eventDependencyService;

	private BillingRatesRepository billingRatesRepository;

	private static final String EOD = "EOD";

	@Autowired
	public CslTicketfeeConfigEventHandler(DataEventService dataEventService,
			DataEventDependencyService eventDependencyService, BillingRatesRepository billingRatesRepository) {

		this.dataEventService = dataEventService;
		this.eventDependencyService = eventDependencyService;
		this.billingRatesRepository = billingRatesRepository;

	}

	@Override
	public DataEvent createSubType(List<DataEvent> dataEventList, DataTemplate template,
			DataEvent cslEventToBeProcessed) {

		//get entity from params
		JsonObject jsonObject = JsonParser.parseString(cslEventToBeProcessed.getParams()).getAsJsonObject();
		String accountNumber = jsonObject.has(DataPublisherConstants.ACCOUNT_NUMBER) ? jsonObject.get(DataPublisherConstants.ACCOUNT_NUMBER).getAsString() : null;
		if(!Constants.ALL.equalsIgnoreCase(accountNumber)){
			return null;
		}
		String entity = jsonObject.has(DataPublisherConstants.ENTITY) ? jsonObject.get(DataPublisherConstants.ENTITY).getAsString() : null;

		List<String> entityList;

		if (DataPublisherConstants.CFE.equalsIgnoreCase(entity)) {
			entityList = Collections.singletonList(DataPublisherConstants.CFE);

		} else {
			entityList = Arrays.asList(DataPublisherConstants.CFSECURED, DataPublisherConstants.CFCO);

		}

		Comparator<DataEvent> eventAsc = (e1, e2) -> Integer.compare(e1.getEventId(), e2.getEventId());
		List<DataEvent> sortDataEventList = dataEventList.stream().sorted(eventAsc).collect(Collectors.toList());


		List<BillingRates> billingRates  = getUpdatedBillingRates(cslEventToBeProcessed.getBusinessDate(), entityList);
        		
		createEvents(cslEventToBeProcessed, billingRates, sortDataEventList);

		return sortDataEventList.get(sortDataEventList.size() - 1);
	}

	private void createEvents(DataEvent cslEventToBeProcessed, List<BillingRates> billingRates,
			List<DataEvent> sortDataEventList) {
		if (!billingRates.isEmpty()) {
			Map<LocalDate, Set<String>> acctsbyDate = getAcctsByDate(billingRates);
			LocalDate startDate = billingRates.get(0).getStartDate();
	        List<LocalDate> dateRange = DateUtils.getWeekdaysBetween(startDate,cslEventToBeProcessed.getBusinessDate().toLocalDate().minusDays(1));
	        dateRange.stream()
	        .forEach(date -> {
				Set<String> accounts = getAcctsfromEffectiveStartDates(date, acctsbyDate);
				
				createConfigEvents(accounts, date, sortDataEventList);
			});
		}

	}

	private List<BillingRates> getUpdatedBillingRates(Date businessDate, List<String> entityList) {
		log.info("CslTicketfeeConfigEventHandler: In getUpdatedBillingRates method with businessDate:{} and entityList: {}", businessDate, entityList);
		List<Object[]> objectRates = billingRatesRepository.getTicketfeeConfigUpdateEOD(businessDate, entityList);
		return objectRates.stream().map(object -> buildBillingRate(object)).collect(Collectors.toList());
	}

	private BillingRates buildBillingRate(Object[] object) {
		BillingRates billingRates = new BillingRates();
		billingRates.setAcctNbr(String.valueOf(object[0]));
		billingRates.setStartDate(LocalDate.parse(String.valueOf(object[1])));
		return billingRates;

	}

	private Set<String> getAcctsfromEffectiveStartDates(LocalDate date, Map<LocalDate, Set<String>> acctsbyDate) {
		// TODO Auto-generated method stub
		Set<String> accts = new HashSet<String>();
		for (Entry<LocalDate, Set<String>> acctsByDate : acctsbyDate.entrySet()) {
			LocalDate startDate = acctsByDate.getKey();
			if (date.isAfter(startDate) || date.equals(startDate)) {
				accts.addAll(acctsByDate.getValue());
			}
		}

		return accts;
	}

	private Map<LocalDate, Set<String>> getAcctsByDate(List<BillingRates> billingRates) {
		Map<LocalDate, Set<String>> acccountsByDate = new HashedMap<LocalDate, Set<String>>();
		Map<LocalDate, List<BillingRates>> sortdatesforRates = billingRates.stream()
				.collect(Collectors.groupingBy(BillingRates::getStartDate));
		sortdatesforRates.forEach((date, finRates) -> {
			Set<String> acctNbrs = finRates.stream().map(fin -> fin.getAcctNbr()).collect(Collectors.toSet());
			acccountsByDate.put(date, acctNbrs);
		});
		return acccountsByDate;
	}

	private void createConfigEvents(Set<String> accounts, LocalDate date, List<DataEvent> sortDataEventList) {
		// TODO Auto-generated method stub
		Map<String, Object> paramMap = getParamMap(accounts);
		String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
		DataEvent newEvent = dataEventService.createCslDataEvent(Constants.TICKET_FEE_CALCULATOR, date, EOD,
				DataPublisherConstants.DB_STATUS_PENDING, params);
		createEventDependencyBasedOnPendingEvents(newEvent, sortDataEventList);
		sortDataEventList.add(newEvent);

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

	private Map<String, Object> getParamMap(Set<String> accounts) {
		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
		String params = String.join(",", accounts);
		paramMap.put("accountNumber", params);
		return paramMap;
	}

}
