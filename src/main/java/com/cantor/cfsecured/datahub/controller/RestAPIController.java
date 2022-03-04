package com.cantor.cfsecured.datahub.controller;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cantor.cfsecured.datahub.service.DataEventService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Component
@RequestMapping(value = "/restTemplate")
@RestController
@Slf4j
public class RestAPIController {

	@Autowired
	private DataEventService dataEventService;

	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

	@Value("${spacaccess.signin.url}")
	private String spacAccessSigninURL;

	@Value("${spacaccess.api.username}")
	private String spacAccessUserid;
	
	@Value("${spacaccess.api.password}")
	private String spacAccessPassword;

	@RequestMapping(value = "/trigger/benchmarkrate-load", method = RequestMethod.GET)
	public String benchMarkRateProcessing(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - benchmarkrate-load for {}", businessDate);
		this.dataEventService.createDataEvent("LoadBenchMarkDetails", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}

	@RequestMapping(value = "/trigger/bval-prices", method = { RequestMethod.POST, RequestMethod.GET })
	public String bvalPriceProcessing(@RequestParam("PriceDate") Date priceDate,
			@RequestParam("PriceType") String priceType, @RequestParam("SubscriberCode") String subscriberCode) {
		log.info("taxlots - bvalPrice-load for {}", priceDate);
		// put the parameters in the order to form the actual resttemplateURL-httpmethod
		// needs to set if its POST call
		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
		String busDate = DATE_FORMAT.format(priceDate);
		paramMap.put("PriceDate", busDate);
		paramMap.put("PriceType", priceType);
		paramMap.put("SubscriberCode", subscriberCode);
		paramMap.put("HttpMethod", RequestMethod.POST);
		String params = getUpdatedParamsJson(paramMap);
		if (params != null) {
			this.dataEventService.createDataEvent("LoadBvalPriceDetails", priceDate.toLocalDate(), "EOD", params);
		}
		return "SUCCESS";
	}

	@RequestMapping(value = "/trigger/spac-pull", method = RequestMethod.GET)
	public String pullSpacData(@RequestParam("BusinessDate") Date businessDate) {
		log.info("Pull SPAC data for {}", businessDate);
		Map<String, Object> paramMap = new LinkedHashMap<String, Object>();

		paramMap.put("tokenRequired", Boolean.TRUE);
		paramMap.put("signInUrl", spacAccessSigninURL);
		paramMap.put("password", spacAccessPassword);
		paramMap.put("userName", spacAccessUserid);
		paramMap.put("HttpMethod", RequestMethod.POST);
		
		String params = getUpdatedParamsJson(paramMap);
		this.dataEventService.createDataEvent("SpacDataPull", businessDate.toLocalDate(), "EOD", params);
		return "SUCCESS";
	}

	private String getUpdatedParamsJson(Map<String, Object> paramMap) {
		log.info("paramMap" + paramMap.toString());
		String jsonObj = null;
		if (paramMap.size() > 0) {

			try {
				jsonObj = new ObjectMapper().writeValueAsString(paramMap);
				log.info("params JSON1  -> {}", jsonObj.toString());
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}
		return jsonObj;
	}
}
