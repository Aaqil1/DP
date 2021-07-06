package com.cantor.cfsecured.datahub.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.service.PendingJobService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PendingJobScheduler {

	@Autowired
	private PendingJobService pendingJobService;
	
	@Scheduled(cron="0 0/5 * * * *")
	public void processReadyRecords() {
		log.info("Entering PendingJobScheduler {}", System.currentTimeMillis());
		
		pendingJobService.processAllPendingRecords();
		
		log.info("Exiting PendingJobScheduler {}", System.currentTimeMillis());
	}
	
}
