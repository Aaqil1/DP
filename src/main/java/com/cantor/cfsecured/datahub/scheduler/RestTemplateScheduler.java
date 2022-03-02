package com.cantor.cfsecured.datahub.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.dao.DataEventRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.service.RestTemplateReaderService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RestTemplateScheduler {
	@Autowired
	private RestTemplateReaderService restTemplateReaderService;

	
	@Autowired
	private DataEventRepository dataEventRepository;

	
	@Scheduled(fixedDelay = 5000)
	public void processReadyRestTemplateEvents() {
		log.info("Entering RestTemplateScheduler {}", System.currentTimeMillis());
		this.dataEventRepository.getReadyRestTemplateEvents().forEach(dataEvent -> 
		process(dataEvent));
		log.info("Exiting RestTemplateScheduler {}", System.currentTimeMillis());
	}

	private void process(DataEvent dataEvent) {
		this.restTemplateReaderService.processRestEvents(dataEvent);
	}
}
