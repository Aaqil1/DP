package com.cantor.cfsecured.datahub.service;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.commons.collections4.map.HashedMap;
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
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lombok.extern.slf4j.Slf4j;

@Slf4j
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
		List<FinancingRates> debitRates = new ArrayList<FinancingRates>();
		List<FinancingRates> creditRates = new ArrayList<FinancingRates>();

		List<DataEvent> sortDataEventList = dataEventList.stream().sorted(getComparatorForEventId())
				.collect(Collectors.toList());


		List<FinancingRates> financialRates = getUpdatedFinancingRates(cslEventToBeProcessed.getBusinessDate(),entityList);
		
		if(!financialRates.isEmpty())
		{
			createSubeventsForDebitCalc(debitRates, cslEventToBeProcessed, sortDataEventList, financialRates);

			createSubEventForCreditCalc(cslEventToBeProcessed, creditRates, sortDataEventList, financialRates);

			if (DataPublisherConstants.CFE.equalsIgnoreCase(entity))
				createSubeventsForShortSaleProceedCalc(cslEventToBeProcessed, creditRates, sortDataEventList, financialRates);
			
		}
	
		return sortDataEventList.get(sortDataEventList.size() - 1);
	}

	private void createSubEventForCreditCalc(DataEvent cslEventToBeProcessed, List<FinancingRates> creditRates,
			List<DataEvent> sortDataEventList, List<FinancingRates> financialRates) {

		Predicate<Integer> predicate = finRate -> (Constants.GRADE_ID == finRate);
		createSubEvents(cslEventToBeProcessed, financialRates, predicate, creditRates, sortDataEventList,
				Constants.ABF_CREDIT);
	}

	private void createSubeventsForDebitCalc(List<FinancingRates> debitRates, DataEvent cslEventToBeProcessed,
			List<DataEvent> sortDataEventList, List<FinancingRates> financialRates) {

		Predicate<Integer> predicate = finRate -> (Constants.GRADE_ID != finRate && Constants.SHORT_SALE_PROCEED_GRADE_ID != finRate);
		createSubEvents(cslEventToBeProcessed, financialRates, predicate, debitRates, sortDataEventList,
				Constants.ABF_DEBIT);

	}

	private void createSubeventsForShortSaleProceedCalc(DataEvent cslEventToBeProcessed, List<FinancingRates> creditRates,
											 List<DataEvent> sortDataEventList, List<FinancingRates> financialRates) {

		Predicate<Integer> predicate = finRate -> (Constants.SHORT_SALE_PROCEED_GRADE_ID == finRate);
		createSubEvents(cslEventToBeProcessed, financialRates, predicate, creditRates, sortDataEventList,
				Constants.SHORT_SALE_PROCEED);
	}

	private void createSubEvents(DataEvent cslEventToBeProcessed, List<FinancingRates> financialRates,
			Predicate<Integer> predicate, List<FinancingRates> filterRates, List<DataEvent> sortDataEventList,
			String templateName) {

		Map<String, List<FinancingRates>> ratesbyAccount = getFilteredListOfRates(financialRates, predicate);
		filterRates = ratesbyAccount.values().stream().map(x -> x.get(0)).collect(Collectors.toList());
		if (!filterRates.isEmpty()) {
			Map<BigDecimal, List<String>> acctsbyDate = getAcctsByDate(filterRates);
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
			Map.Entry<BigDecimal, List<String>> firstAcctsByDate = acctsbyDate.entrySet().iterator().next();
			BigDecimal effStartDate = firstAcctsByDate.getKey();
			LocalDate startDate = LocalDate.parse(effStartDate.toString(), formatter);

			List<LocalDate> dateRange = DateUtils.getDatesBetween(startDate,
					cslEventToBeProcessed.getBusinessDate().toLocalDate().minusDays(1));
          		
			dateRange.stream()
			.forEach(date -> {
				List<String> accounts = getAcctsfromEffectiveStartDates(date, acctsbyDate);
				createConfigEvents(accounts, date, sortDataEventList, templateName);
			});
		}

	}

	private void createConfigEvents(List<String> accounts, LocalDate date, List<DataEvent> sortDataEventList,
			String templateName) {
		// TODO Auto-generated method stub
		Map<String, Object> paramMap = getParamMap(accounts);
		String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
			DataEvent newEvent = dataEventService.createCslDataEvent(templateName, date, EOD,
					DataPublisherConstants.DB_STATUS_PENDING, params);
			createEventDependencyBasedOnPendingEvents(newEvent, sortDataEventList);
			sortDataEventList.add(newEvent);
		
	}

	private List<String> getAcctsfromEffectiveStartDates(LocalDate date, Map<BigDecimal, List<String>> acctsbyDate) {
		// TODO Auto-generated method stub
		List<String> accts = new ArrayList<String>();
		for (Entry<BigDecimal, List<String>> acctsByDate : acctsbyDate.entrySet()) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
			LocalDate startDate = LocalDate.parse(acctsByDate.getKey().toString(), formatter);
			if (date.isAfter(startDate) || date.equals(startDate)) {
				accts.addAll(acctsByDate.getValue());
			}
		}

		return accts;
	}

	private Map<String, Object> getParamMap(List<String> accounts) {
		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
		String params = String.join(",", accounts);
		paramMap.put("accountNumber", params);
		return paramMap;
	}

	private List<FinancingRates> getUpdatedFinancingRates(Date businessDate, List<String> entityList) {
		log.info("CslAbfConfigEventHandler: In getUpdatedFinancingRates method with businessDate:{} and entityList: {}", businessDate, entityList);
		List<Object[]> objectRates = financialRatesRepositery.getAbfConfigUpdateEOD(businessDate,entityList);
		return objectRates.stream().map(object -> buildFinancialRate(object))
				.collect(Collectors.toList());
	}

	private Map<BigDecimal, List<FinancingRates>> getRatesByDate(List<FinancingRates> rates) {
		return rates.stream()
				.collect(Collectors.groupingBy(FinancingRates::getEffectiveStartDt));
	}

	private Map<String, List<FinancingRates>> getFilteredListOfRates(List<FinancingRates> financialRates,
			Predicate<Integer> predicate) {
		return financialRates.stream()
				.filter(fin -> predicate.test(fin.getGradeId().intValue()))
				.collect(Collectors.groupingBy(FinancingRates::getAcctNbr));
	}

	private FinancingRates buildFinancialRate(Object[] object) {
		FinancingRates financingRates = new FinancingRates();
		financingRates.setAcctNbr(String.valueOf(object[0]));
		financingRates.setGradeId(new BigDecimal(String.valueOf(object[1])));
		financingRates.setEffectiveStartDt(new BigDecimal(String.valueOf(object[2])));
		return financingRates;
	}



	private Comparator<DataEvent> getComparatorForEventId() {
		return Comparator.comparing(DataEvent::getEventId);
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
	
	private Map<BigDecimal, List<String>> getAcctsByDate(List<FinancingRates> rates) {

		Map<BigDecimal, List<String>> acccountsByDate = new HashedMap<BigDecimal, List<String>>();
		Map<BigDecimal, List<FinancingRates>> sortdatesforRates = getRatesByDate(rates);
		sortdatesforRates.forEach((date, finRates) -> {
			List<String> acctNbrs = finRates.stream().map(fin -> fin.getAcctNbr()).collect(Collectors.toList());
			acccountsByDate.put(date, acctNbrs);
		});
		return acccountsByDate;
	}
	
}
