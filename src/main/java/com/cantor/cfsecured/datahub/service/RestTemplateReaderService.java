package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.model.DataEvent;

public interface RestTemplateReaderService {

	void processRestEvents(DataEvent dataEventId);

}
