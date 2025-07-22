package com.cantor.cfsecured.datahub.controller;

import com.cantor.cfsecured.datahub.service.DataTemplateService;
import com.cantor.cfsecured.datahub.service.XmlFileReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(value="/occprice")
@RestController
@Slf4j
public class OCCPriceController {
	
	@Autowired
	private DataTemplateService dataTemplateService;

	@Autowired
	private XmlFileReader occPricesFileReader;
	
	@RequestMapping(value="/getOCCPrices", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
	public void getOCCPrices() {
		occPricesFileReader.processFile(null, null);
	}
	

}
