package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;
import java.util.List;

import com.cantor.cfsecured.datahub.model.DataEventParameters;

public interface ReprocessorService {

	public void prepareDataForReprocessing(Date businessDate, String acctNbr,
			Long productId);
	
	public List<Date> findAllBusinessDaysTillDate(Date businessDate);
	
	public String createJsonParameters(DataEventParameters parameters);
	
	public DataEventParameters createEventParameters(String acctNbr, String productId);
}
