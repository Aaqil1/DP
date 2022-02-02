package com.cantor.cfsecured.datahub.controller;

import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cantor.cfsecured.datahub.service.DataEventService;

import lombok.extern.slf4j.Slf4j;

@RequestMapping(value = "/data-event")
@RestController
@Slf4j
public class DataEventController {

	@Autowired
	private DataEventService dataEventService;
	
	@RequestMapping(value = "/trigger/abf-calculator", method = RequestMethod.GET)
	public String triggerDailyJob(@RequestParam("BusinessDate") Date businessDate) {
		log.info("ABF - triggering abf-calculator job for {}", businessDate);
		this.dataEventService.createDataEvent("ABF_billing_calculator", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}
	
	@RequestMapping(value = "/trigger/credit-calculator", method = RequestMethod.GET)
	public String triggerCreditDaily(@RequestParam("BusinessDate") Date businessDate) {
		log.info("ABF - triggering abf-credit job for {}", businessDate);
		this.dataEventService.createDataEvent("ABF_credit_calculator", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}
}
