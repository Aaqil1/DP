package com.cantor.cfsecured.datahub.scheduler;

import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.dao.BuisnessDateRepository ;
import com.cantor.cfsecured.datahub.service.DataEventService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RefDataScheduler {
	
	private DataEventService dataEventService;
	
	private BuisnessDateRepository businessDateRepository;
	
	@Autowired
	public RefDataScheduler(DataEventService dataEventService, BuisnessDateRepository businessDateRepository) {
		this.dataEventService = dataEventService;
		this.businessDateRepository = businessDateRepository;

	}
	
	
	@Scheduled(cron = "0 0 3 * * MON-FRI")
	public void createEventForInstrumentLoad() {
		
		log.info(" Trigger instrument load --");
		Date date  = businessDateRepository.findKnowdateByActiveNd(Constants.ACTIVE_FLAG);
		
		this.dataEventService.createDataEvent("InstrumentListingDataLoad", date.toLocalDate(), "EOD", null);
		
		log.info(" The event created for ref data instrument load ");
	}
	
	
	@Scheduled(cron = "0 30 3 * * MON-FRI")
	public void createEventForListingPriceLoad() {
		
		log.info(" Trigger listing prices  load --");
		
		Date date  = businessDateRepository.findKnowdateByActiveNd(Constants.ACTIVE_FLAG);

		this.dataEventService.createDataEvent("Listing_Prices", date.toLocalDate(), "EOD", null );
	
		log.info(" The event created for ref data prices  load for {} ", date);
	}
	
	@Scheduled(cron = "0 30 3 * * MON-FRI")
	public void createEventForLtidUltidDataLoad() {
		
		log.info(" Trigger Ltid Ultid data load --");
		
		Date date  = businessDateRepository.findKnowdateByActiveNd(Constants.ACTIVE_FLAG);

		this.dataEventService.createDataEvent("LTID_ULTID_DATA_LOAD", date.toLocalDate(), "EOD", null );
	
		log.info(" The event created for Ltid Ultid data load for {} ", date);
	}
}
