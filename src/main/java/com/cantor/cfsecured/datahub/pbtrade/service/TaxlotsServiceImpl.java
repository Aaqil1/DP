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
public class TaxlotsServiceImpl implements TaxlotsService {

	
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
		Iterable<IntraTaxlots> intraTaxlots= intrataxlotsRepository.findAllOpenTaxlotsbyDate(businessdate);
		List<EodTaxlots> eodTaxlotlist=new ArrayList<>();
		log.info("Start Time: "+System.currentTimeMillis());
		
		  eodTaxlotlist=IntraToEodTaxlots.getMappinglist(intraTaxlots,businessdate);
		  taxlotsRepository.saveAll(eodTaxlotlist);
		  log.info("End Time: "+System.currentTimeMillis());
		
	}
	
	@Override
	public void updatePriceforOpenTaxlots(Date businessdate) {
		intrataxlotsRepository.updatePriceforOpenTaxlots(businessdate);
	}

	@Override
	public Iterable<EodTaxlotsRecon> getTaxlotRecondiff(Date businessdate) {
		return taxlotsReconRepository.getTaxlotRecondiff(businessdate);
	}

}
