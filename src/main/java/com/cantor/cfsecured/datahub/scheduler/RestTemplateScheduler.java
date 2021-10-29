package com.cantor.cfsecured.datahub.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.dao.DataEventRepository;
import com.cantor.cfsecured.datahub.service.RestTemplateReaderService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RestTemplateScheduler {
	@Autowired
	private RestTemplateReaderService restTemplateReaderService;

	
	@Autowired
	private DataEventRepository dataEventRepository;

	
	@Scheduled(cron="0/5 * * * * *")
	public void processReadyRestTemplateEvents() {
		log.info("Entering RestTemplateScheduler {}", System.currentTimeMillis());
		this.dataEventRepository.getReadyRestTemplateEvents().forEach(dataEvent -> 
		process(dataEvent.getEventId()));
		log.info("Exiting RestTemplateScheduler {}", System.currentTimeMillis());
	}

	private void process(Integer dataEventId) {
		this.restTemplateReaderService.processRestEvents(dataEventId);
	}
}
