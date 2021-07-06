package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlotsRecon;
import com.cantor.cfsecured.datahub.pbtrade.model.IntraTaxlots;

@Service
public interface IntraTaxlotsService {

	Iterable<IntraTaxlots> findAllOpenTaxlotsbyDate(Date businessDate);

	void updatePriceforOpenTaxlots(Date businessDate);

	void loadEodtaxlot(Date businessDate);

	Iterable<EodTaxlotsRecon> getTaxlotRecondiff(Date businessdate);
	
	void computeDividend(Date businessdate);

	void copyOpenIntraTaxlotsToEod(Date businessDate);
	
	void copyFctIntraDerivedPos(Date businessDate );
}
