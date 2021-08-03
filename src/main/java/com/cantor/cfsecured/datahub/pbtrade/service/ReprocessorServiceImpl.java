package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.pbtrade.dao.IntraTaxlotsRepository;

@Component
public class ReprocessorServiceImpl implements ReprocessorService{
	
	@Autowired
	private IntraTaxlotsRepository taxlots;

	@Override
	public void prepareDataForReprocessing(Date businessDate, String acctNbr, String productId) {
		
		taxlots.prepareForReprocessing(businessDate, acctNbr, productId);
	}

	
	
}
