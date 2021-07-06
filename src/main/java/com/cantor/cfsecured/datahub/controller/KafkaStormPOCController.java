package com.cantor.cfsecured.datahub.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cantor.cfsecured.datahub.service.KafkaPublisherService;

import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class KafkaStormPOCController {


	
	@Autowired
	private KafkaPublisherService kafkaStormService;
	
	
	
	
	@RequestMapping(value="/data/{count}", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public  List<String> getData(@PathVariable("count") int resultCount) {
		log.info("result count {}",resultCount);
		//return kafkaStormService.getData(resultCount);
		return null;
	}
}
