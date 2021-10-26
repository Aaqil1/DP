package com.cantor.cfsecured.datahub.scheduler;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.benchmark.service.BenchMarkRateLoadService;
import com.cantor.cfsecured.datahub.service.TradeMessageReaderService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BenchMarkRateLoadScheduler {

	@Autowired
	private BenchMarkRateLoadService benchMarkRateLoadService;
	
	//@Scheduled(cron="0 0 0/15 * * MON-FRI")
	public void loadBenchMarkRateDetails() {
		log.info("Entering BenchMarkRateLoadScheduler {}", System.currentTimeMillis());
		
		benchMarkRateLoadService.loadBenchMarkRateDetails();
		
		log.info("Exiting BenchMarkRateLoadScheduler {}", System.currentTimeMillis());
	}
}
