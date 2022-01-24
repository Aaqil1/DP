package com.cantor.cfsecured.datahub.controller;

import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cantor.cfsecured.datahub.service.DataEventService;

import lombok.extern.slf4j.Slf4j;

@RequestMapping(value = "/billing")
@RestController
@Slf4j
public class BillingController {

	@Autowired
	private DataEventService dataEventService;

	@RequestMapping(value = "/trigger/dailyAccruals", method = RequestMethod.GET)
	public String triggerDailyJob(@RequestParam("BusinessDate") Date businessDate) {
		log.info("Load_Daily_Accurals - triggering job for {}", businessDate);
		this.dataEventService.createDataEvent("Load_Daily_Accurals", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}

}
