package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.dao.BuisnessDateRepository;
import com.cantor.cfsecured.datahub.model.DataEventParameters;
import com.cantor.cfsecured.datahub.pbtrade.dao.IntraTaxlotsRepository;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class ReprocessorServiceImpl implements ReprocessorService{
	
	public static final String ALL = "ALL";
	
	@Autowired
	private IntraTaxlotsRepository taxlots;
	
	@Autowired
	private BuisnessDateRepository dateRepository;

	@Override
	public void prepareDataForReprocessing(Date businessDate, String acctNbr, Long productId) {
		
		taxlots.prepareForReprocessing(businessDate, acctNbr, productId);
	}

	@Override
	public List<Date> findAllBusinessDaysTillDate(Date businessDate) {
		
		return dateRepository.findAllBusinessDaysTillDate(businessDate);
	}
	
	
	@Override
	public String createJsonParameters(DataEventParameters parameters) {
		
		String json = null;
			
		 ObjectMapper mapper = ObjectMapperUtil.getObjectMapper();
         try {
             json = mapper.writeValueAsString(parameters);
           
         } catch (JsonProcessingException e) {
             e.printStackTrace();
         }
         
         return json;
	}

	@Override
	public DataEventParameters createEventParameters(String acctNbr, String productId) {
		DataEventParameters parameters = new DataEventParameters();
		if(StringUtils.isNotBlank(acctNbr)) {
			parameters.setAccountNumber(acctNbr);
		}else {
			parameters.setAccountNumber(ALL);
		}
		if(StringUtils.isNotBlank(productId)){
			parameters.setProductId(Long.valueOf(productId));
		}else {
			parameters.setProductId(Long.valueOf(0));
		}
		return parameters;
	}
	
	
}
