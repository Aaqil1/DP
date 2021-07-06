package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cantor.cfsecured.datahub.pbtrade.dao.EODTaxlotsReconRepository;
import com.cantor.cfsecured.datahub.pbtrade.dao.IntraTaxlotsRepository;
import com.cantor.cfsecured.datahub.pbtrade.dao.TaxlotsRepository;
import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlots;
import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlotsRecon;
import com.cantor.cfsecured.datahub.pbtrade.model.IntraTaxlots;
import com.cantor.cfsecured.datahub.rowmapper.IntraToEodTaxlots;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class IntraTaxlotsServiceImpl implements IntraTaxlotsService {

	@Autowired
	private IntraTaxlotsRepository intrataxlotsRepository;

	@Autowired
	private TaxlotsRepository taxlotsRepository;

	@Autowired
	private EODTaxlotsReconRepository taxlotsReconRepository;


	public Iterable<IntraTaxlots> findAllOpenTaxlotsbyDate(Date businessdate) {
		Iterable<IntraTaxlots> intraTaxlots = intrataxlotsRepository.findAllOpenTaxlotsbyDate(businessdate);
		return intraTaxlots;
	}

	@Transactional("activityTransactionManager")
	public void loadEodtaxlot(Date businessdate) {

		Iterable<IntraTaxlots> intraTaxlots = intrataxlotsRepository.findAllOpenTaxlotsbyDate(businessdate);
		List<EodTaxlots> eodTaxlotlist = new ArrayList<>();
		long startTime = System.currentTimeMillis();
		/*
		 * int size=0; for (IntraTaxlots taxlot : intraTaxlots) {
		 * log.info("Loading into EOD table"); EodTaxlots
		 * eodTaxlot=IntraToEodTaxlots.getMapping(taxlot,businessdate); EodTaxlots
		 * persistedObj = taxlotsRepository.save(eodTaxlot);
		 * log.info("EOD oject : "+persistedObj.toString()); size++;}
		 * log.info("Number of rows inserted into EOD table from intra table : " +size);
		 */

		eodTaxlotlist = IntraToEodTaxlots.getMappinglist(intraTaxlots, businessdate);
		taxlotsRepository.saveAll(eodTaxlotlist);
		long duration = System.currentTimeMillis() - startTime;
		log.info("Duration : " + duration);
	}

	@Override
	public void updatePriceforOpenTaxlots(Date businessdate) {
		intrataxlotsRepository.updatePriceforOpenTaxlots(businessdate);
	}

	@Transactional("activityTransactionManager")
	@Override
	public Iterable<EodTaxlotsRecon> getTaxlotRecondiff(Date businessdate) {
		return taxlotsReconRepository.getTaxlotRecondiff(businessdate);
	}

	@Override
	public void computeDividend(Date businessdate) {
		intrataxlotsRepository.updateDividendForTaxlots(businessdate);
	}
	
	@Override
	public void copyOpenIntraTaxlotsToEod(Date businessDate) {
		intrataxlotsRepository.copyOpenIntraTaxlotsToEod(businessDate);
	}

	@Override
	public void copyFctIntraDerivedPos(Date businessDate ) {
		intrataxlotsRepository.copyFctIntraDerivedPos(businessDate);
	}

}
