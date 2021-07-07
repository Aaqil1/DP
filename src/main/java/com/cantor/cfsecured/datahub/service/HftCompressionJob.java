package com.cantor.cfsecured.datahub.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;

@Component
public class HftCompressionJob implements CslJobHandler {
	
	@Autowired
	private DataEventService dataEventService;

	@Override
	public DataEvent addSubEvent(DataTemplate template, DataEvent event) {
		
		return dataEventService.createCslDataEvent("HFT_Activities_FctIntraTaxlots",
				event.getBusinessDate().toLocalDate(), "EOD", DataPublisherConstants.DB_STATUS_PENDING);
	}

}
