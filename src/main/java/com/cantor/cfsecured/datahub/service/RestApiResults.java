package com.cantor.cfsecured.datahub.service;

import java.util.List;

public interface RestApiResults {


	public List<Object> getRestApiResults(Integer templateId, Object apiResults, String businessDate,
			Integer dataEventId);

}
