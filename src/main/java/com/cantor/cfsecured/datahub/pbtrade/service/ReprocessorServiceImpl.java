package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.dao.BuisnessDateRepository;
import com.cantor.cfsecured.datahub.model.DataEventParameters;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.pbtrade.dao.IntraTaxlotsRepository;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.service.DataTemplateService;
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

	@Autowired
	private DataEventService dataEventService;
	
	@Autowired
	private DataTemplateService dataTemplateService;
	
	@Override
	public void performReprocessing(Date businessDate,Date toDate, String acctNbr, String productId) {
		
		DataEventParameters parameters = createEventParameters(acctNbr, productId);
		String json = createJsonParameters(parameters);
		
		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}
		prepareDataForReprocessing(businessDate,toDate, parameters.getAccountNumber(), parameters.getProductId());
		
		DataTemplate dataTemplate = dataTemplateService.findDataTemplateByName(Constants.YTD_REPROCESS);
		
		dataEventService.createDataEventForDateRange(dataTemplate.getTemplateId(),
				dataTemplate.getTemplateName(), businessDate.toLocalDate(), toDate.toLocalDate(), json);
		
	}	
	
	
	@Override
	public List<Date> findAllBusinessDaysTillDate(Date businessDate) {
		
		return dateRepository.findAllBusinessDaysTillDate(businessDate);
	}
	
	
	
	@Override
	public void prepareDataForReprocessing(Date businessDate,Date toDate, String acctNbr, Long productId) {
		
		taxlots.prepareForReprocessing(businessDate,toDate, acctNbr, productId);
	}
	
	private String createJsonParameters(DataEventParameters parameters) {
		
		String json = null;
			
		 ObjectMapper mapper = ObjectMapperUtil.getObjectMapper();
         try {
             json = mapper.writeValueAsString(parameters);
           
         } catch (JsonProcessingException e) {
             e.printStackTrace();
         }
         
         return json;
	}

	
	private DataEventParameters createEventParameters(String acctNbr, String productId) {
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
