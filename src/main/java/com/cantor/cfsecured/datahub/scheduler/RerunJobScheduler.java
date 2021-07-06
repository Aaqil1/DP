package com.cantor.cfsecured.datahub.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.service.RerunJobService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RerunJobScheduler {

	@Autowired
	private RerunJobService rerunJobService;
	
	//@Scheduled(cron="0 0 * * * *")
	@Scheduled(cron="0 0/5 * * * *")
	public void processReadyRecords() {
		log.info("Entering RerunJobScheduler {}", System.currentTimeMillis());
		
		rerunJobService.processAllReadyRecords();
		
		log.info("Exiting RerunJobScheduler {}", System.currentTimeMillis());
	}
	
	
}
