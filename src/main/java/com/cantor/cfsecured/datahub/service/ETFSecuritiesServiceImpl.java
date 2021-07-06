package com.cantor.cfsecured.datahub.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.dao.ETFSecuritiesRepository;
import com.cantor.cfsecured.datahub.model.ETFClassification;
	
@Component
public class ETFSecuritiesServiceImpl implements ETFSecuritiesService {

	@Autowired
	private ETFSecuritiesRepository etfSecuritiesRepository;
	
	@Override
	public Iterable<ETFClassification> getAllEtfSecurities() {
		Iterable<ETFClassification> etfClassification = etfSecuritiesRepository.findAll();
		return etfClassification;
	}

}
