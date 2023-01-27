package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;

public interface PostProcessor {
	
	void postProcessDataEvent(DataEvent event, DataTemplate template);

}