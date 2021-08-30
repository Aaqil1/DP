package com.cantor.cfsecured.datahub.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.dao.DataEventRepository;
import com.cantor.cfsecured.datahub.service.DataBaseReader;

@Component
public class DatabaseDataEventScheduler {
	
	@Autowired
	private DataEventRepository dataEventRepository;
	
	@Autowired
	private DataBaseReader dataBaseReader;

	//@Scheduled(cron="0/30 * * * * *")
	@Scheduled(fixedDelay = 15000)
	public void processReadyDatabaseDataEvents() {
		this.dataEventRepository.getDBDataEventsInReady().forEach(dataEvent -> process(dataEvent.getEventId()));
	}
	
	//@Async
	private void process(Integer dataEventId) {
		this.dataBaseReader.process(dataEventId);
	}
}
