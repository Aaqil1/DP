package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.model.DataEvent;

import java.util.List;

public interface RestApiResults {


	public List<Object> getRestApiResults(Integer templateId, Object apiResults, String businessDate,
			DataEvent dataEvent);

}
