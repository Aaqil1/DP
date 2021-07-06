package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;

import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlotsRecon;

public interface TaxlotsService {

	void updatePriceforOpenTaxlots(Date businessdate);

	Iterable<EodTaxlotsRecon> getTaxlotRecondiff(Date businessdate);

}
