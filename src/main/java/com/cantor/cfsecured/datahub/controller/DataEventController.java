package com.cantor.cfsecured.datahub.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.util.CollectionUtils;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.utils.DateUtils;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;

import lombok.extern.slf4j.Slf4j;

@RequestMapping(value = "/data-event")
@RestController
@Slf4j
public class DataEventController {
	
	
	private DataEventService dataEventService;

	@Autowired
	public DataEventController(DataEventService dataEventService) {
		this.dataEventService = dataEventService;
	}

	
	
	@RequestMapping(value = "/trigger/abf-calculator", method = RequestMethod.GET)
	public String triggerDailyJob(@RequestParam("BusinessDate") Date businessDate,
			@RequestParam(required = false) String accountNumber,
			@RequestParam(required = false) boolean isMTd,
			@RequestParam(required = false, defaultValue = "true") boolean collateralReset,
			@RequestParam(required = false) String entity) {
		
		log.info("ABF - triggering abf-calculator job for {} with MTD flag as  {}", businessDate, isMTd );
		
		if(StringUtils.isEmpty(accountNumber)) {
			accountNumber = Constants.ALL;
		}
		
		if(StringUtils.isEmpty(entity)) {
			entity = Constants.ALL;
		}
		
		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
		paramMap.put("accountNumber", accountNumber);
		paramMap.put("collateralReset", collateralReset);
		paramMap.put("entity", entity);
		String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
		
		if (isMTd) {
		
			LocalDate startDate =	businessDate.toLocalDate().withDayOfMonth(1);
			List<LocalDate> dateRange = DateUtils.getWeekdaysBetween(startDate, businessDate.toLocalDate());
			dateRange.stream().forEach(date ->
				this.dataEventService.createDataEvent(Constants.ABF_DEBIT, date, "EOD", params));
			
		}else {
			this.dataEventService.createDataEvent(Constants.ABF_DEBIT, businessDate.toLocalDate(), "EOD", params);
		}
		return "SUCCESS";
	}
	
	@RequestMapping(value = "/trigger/credit-calculator", method = RequestMethod.GET)
	public String triggerCreditDaily(@RequestParam("BusinessDate") Date businessDate,
			@RequestParam(required = false) String accountNumber,
			@RequestParam(required = false) boolean isMTd,
			@RequestParam(required = false) String entity) {
		log.info("ABF - triggering abf-credit job for {}", businessDate);
		
		
		if(StringUtils.isEmpty(accountNumber)) {
			accountNumber = Constants.ALL;
		}
		
		if(StringUtils.isEmpty(entity)) {
			entity = Constants.ALL;
		}
		
		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
		paramMap.put("accountNumber", accountNumber);
		paramMap.put("entity", entity);
		String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
		
		if (isMTd) {
			
			
			LocalDate startDate =	businessDate.toLocalDate().withDayOfMonth(1);
			List<LocalDate> dateRange = DateUtils.getWeekdaysBetween(startDate, businessDate.toLocalDate());
			dateRange.stream().forEach(date ->
				this.dataEventService.createDataEvent(Constants.ABF_CREDIT, date, "EOD", params));
			
		}else {
		
			this.dataEventService.createDataEvent(Constants.ABF_CREDIT, businessDate.toLocalDate(), "EOD", params);
		}
		return "SUCCESS";
	}
	
	
	@RequestMapping(value = "/trigger/dividendAccrual", method = RequestMethod.GET)
	public String triggerDividendAccrualJob(@RequestParam("BusinessDate") Date businessDate) {
		
		log.info("Dividend Accrual - triggering job for {}", businessDate );
		
		this.dataEventService.createDataEvent("DividendAccrualDataLoad", businessDate.toLocalDate(), "EOD", "");
		
		return "SUCCESS";
	}
	
	
	@RequestMapping(value = "/trigger/instrumentListing", method = RequestMethod.GET)
	public String triggerInstrumentListing(@RequestParam("BusinessDate") Date businessDate) {
		log.info("Instrument Listing job for {}", businessDate);
				
		this.dataEventService.createDataEvent("InstrumentListingDataLoad", businessDate.toLocalDate(), "EOD", null);
		
		log.info(" The event created for ref data instrument load for {} via api trigger",businessDate);
		
		return "SUCCESS";
	}
	
	@RequestMapping(value = "/trigger/listingPrice", method = RequestMethod.GET)
	public String triggerListingPrice(@RequestParam("BusinessDate") Date businessDate) {
		log.info("Listing prices job for {}", businessDate);

		this.dataEventService.createDataEvent("Listing_Prices", businessDate.toLocalDate(), "EOD", null );
	
		log.info(" The event created for ref data prices load for {} via api trigger", businessDate);
		
		return "SUCCESS";
	}
	
	@RequestMapping(value = "/trigger/abfdebitandcreditcalculation", method = RequestMethod.GET)
	public String triggerDailyJobforABFCalculation(@RequestParam("BusinessDate") Date businessDate,
			@RequestParam(required = false) String accountNumber,
			@RequestParam(required = false) String entity) {
		
		log.info("ABF - triggering abf-credit job for {}", businessDate);

		if (StringUtils.isEmpty(accountNumber)) { 
			accountNumber = Constants.ALL;
		}

		if(StringUtils.isEmpty(entity)) {
			entity = Constants.ALL;
		}

		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
		paramMap.put("accountNumber", accountNumber);
		paramMap.put("entity", entity);
		String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
		this.dataEventService.createDataEvent("ABF_EOD", businessDate.toLocalDate(), "EOD", params);
		return "SUCCESS";
		
	}
	
	@RequestMapping(value = "/trigger/ticketfeecalculation", method = RequestMethod.GET)
	public String triggerDailyJobforTicketfeeCalculation(@RequestParam("BusinessDate") Date businessDate,
			@RequestParam(required = false) String accountNumber,@RequestParam(required = false) String entity,
			@RequestParam(required = false) boolean isMTd) {

		log.info("Ticketfee - triggering ticketfee job for {}  with MTD flag as  {}", businessDate, isMTd);

		if (StringUtils.isEmpty(accountNumber)) {
			accountNumber = Constants.ALL;
		}
		
		if (StringUtils.isEmpty(entity)) {
			entity = Constants.ALL;
		}

		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
		paramMap.put("accountNumber", accountNumber);
		paramMap.put("entity", entity);
		String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
		
        if (isMTd) {	
			
			LocalDate startDate =	businessDate.toLocalDate().withDayOfMonth(1);
			List<LocalDate> dateRange = DateUtils.getWeekdaysBetween(startDate, businessDate.toLocalDate());
			dateRange.stream().forEach(date ->
				this.dataEventService.createDataEvent(Constants.TICKET_FEE_EOD, date, Constants.EOD, params));
			
		}else {
			this.dataEventService.createDataEvent(Constants.TICKET_FEE_EOD, businessDate.toLocalDate(), Constants.EOD, params);
		}
		
		
		return "SUCCESS";

	}

	@RequestMapping(value = "/trigger/shortsaleproceed-calculator", method = RequestMethod.GET)
	public String triggerShortSaleProceedDaily(@RequestParam("BusinessDate") Date businessDate,
									 @RequestParam(required = false) String accountNumber,
									 @RequestParam(required = false) boolean isMTd,
									 @RequestParam(required = false) String entity) {

		log.info("ABF - triggering short-sale-proceed job for {} with MTD flag as  {}", businessDate, isMTd);

		if(StringUtils.isEmpty(accountNumber)) {
			accountNumber = Constants.ALL;
		}

		if (StringUtils.isEmpty(entity)) {
			entity = Constants.ALL;
		}

		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
		paramMap.put("accountNumber", accountNumber);
		paramMap.put("entity", entity);
		String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);

		if (isMTd) {

			LocalDate startDate =	businessDate.toLocalDate().withDayOfMonth(1);
			List<LocalDate> dateRange = DateUtils.getWeekdaysBetween(startDate, businessDate.toLocalDate());
			dateRange.stream().forEach(date ->
					this.dataEventService.createDataEvent(Constants.SHORT_SALE_PROCEED, date, "EOD", params));

		}else {

			this.dataEventService.createDataEvent(Constants.SHORT_SALE_PROCEED, businessDate.toLocalDate(), "EOD", params);
		}
		return "SUCCESS";
	}

	@RequestMapping(value = "/trigger/createEvent", method = RequestMethod.POST, consumes = "application/json")
	public String triggerDataEventforTemplateName(@RequestParam("BusinessDate") Date businessDate,
												  @RequestParam("templateName") String templateName,
												  @RequestBody Map<String,Object> paramMap) {
		log.info("Event Creation - triggering  for {} templateName {}", businessDate, templateName);
		String params = null;
		if(!CollectionUtils.isEmpty(paramMap)){
			params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);
		}

		this.dataEventService.createDataEvent(templateName, businessDate.toLocalDate(), "EOD", params);
		return "SUCCESS";

	}
}
