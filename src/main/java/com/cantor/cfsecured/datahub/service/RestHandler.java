package com.cantor.cfsecured.datahub.service;

import java.util.List;

import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;

public interface RestHandler {
	
	DataEvent createSubType(List<DataEvent> dataEventList, DataTemplate template, DataEvent restEventToBeProcessed);
}
