package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;
import java.util.List;

public interface ReprocessorService {

	
	public boolean performReprocessing(Date fromDate,Date toDate, String acctNbr,
			String productId);
	
	public void performReprocessingByPriority(Date fromDate,Date toDate, String acctNbr,
			String productId);
	
	public List<Date> findAllBusinessDaysTillDate(Date businessDate);
	
	public void prepareDataForReprocessing(Date businessDate,Date toDate, String acctNbr, Long productId);
	
	public void performReprocessingHftAccountByPriority(Date businessDate,Date toDate, String acctNbr, String productId);
	
	public void clearTaxlots(Date businessDate,Date toDate, String acctNbr, String productId);

	public void clearTaxlotsPP(Date businessDate, Date toDate, String acctNbr, String productId);

	public boolean performReprocessingPP(Date businessDate, Date toDate, String acctNbr, String productId);

	public void performReprocessingByPriorityPP(Date fromDate,Date toDate, String acctNbr,
											  String productId);

	public void performReprocessingHftAccountByPriorityPP(Date businessDate,Date toDate, String acctNbr, String productId);

	public void prepareDataForReprocessingPP(Date businessDate, Date toDate, String acctNbr, Long productId);
}