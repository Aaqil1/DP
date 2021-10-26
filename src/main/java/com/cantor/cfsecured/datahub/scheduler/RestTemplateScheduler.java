package com.cantor.cfsecured.datahub.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.cantor.cfsecured.datahub.service.RestTemplateReaderService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RestTemplateScheduler {
	@Autowired
	private RestTemplateReaderService restTemplateReaderService;

	// @Scheduled(cron="0 0 0/15 * * MON-FRI")
	public void loadBenchMarkRateDetails() {
		log.info("Entering RestTemplateScheduler {}", System.currentTimeMillis());

		restTemplateReaderService.processRestTemplateTasks();

		log.info("Exiting RestTemplateScheduler {}", System.currentTimeMillis());
	}
}
