package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;

public interface ReprocessorService {

	public void prepareDataForReprocessing(Date businessDate, String acctNbr, String productId);
}
