package com.cantor.cfsecured.datahub.service;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.ETFClassification;

@Service
public interface ETFSecuritiesService {
	
	Iterable<ETFClassification> getAllEtfSecurities();

}
