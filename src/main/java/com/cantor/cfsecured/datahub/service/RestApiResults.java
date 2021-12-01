package com.cantor.cfsecured.datahub.service;

import java.util.List;

public interface RestApiResults {

	public List<Object> getRestApiResults(String templateName, Object apiResults, String businessDate);

}
