package com.cantor.cfsecured.datahub.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.service.TradeMessageReaderService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class TradeMessageReaderScheduler {

	@Autowired
	private TradeMessageReaderService tradeMessageReaderService;
	
	//@Scheduled(cron="0 0 8 * * MON-FRI")
	public void getTradeHubData() {
		log.info("Entering TradeMessageReaderScheduler {}", System.currentTimeMillis());
		
		tradeMessageReaderService.getFctTradeData();
		
		log.info("Exiting TradeMessageReaderScheduler {}", System.currentTimeMillis());
	}
}
