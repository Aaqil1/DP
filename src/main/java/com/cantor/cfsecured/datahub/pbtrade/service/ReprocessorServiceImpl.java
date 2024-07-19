package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.dao.AccountRepository;
import com.cantor.cfsecured.datahub.dao.BuisnessDateRepository;
import com.cantor.cfsecured.datahub.model.DataEventParameters;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.pbtrade.dao.FctTradeActivityRepository;
import com.cantor.cfsecured.datahub.pbtrade.dao.IntraTaxlotsRepository;
import com.cantor.cfsecured.datahub.pbtrade.dao.StockActivityRepository;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.service.DataTemplateService;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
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
	
	@Autowired
	private AccountRepository accountRepository;
	
	@Autowired
	private StockActivityRepository stockActivityRepository;
	
	@Autowired
	private FctTradeActivityRepository fctActivityRepository;
	
	@Override
	public boolean performReprocessing(Date businessDate,Date toDate, String acctNbr, String productId) {
		
		boolean reprocessScheduled = Boolean.FALSE;
		
		String templateName = Constants.YTD_REPROCESS;
		
		DataEventParameters parameters = createEventParameters(acctNbr, productId);
		String json = createJsonParameters(parameters);
		
		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}
		
		prepareDataForReprocessing(businessDate,toDate, parameters.getAccountNumber(), parameters.getProductId());
		
		if(!ALL.equals(parameters.getAccountNumber())) {
		
			templateName = getTemplateBasedOnAccountActivity(businessDate, toDate,
					templateName, parameters);
		}
		
		if (templateName != null) {
			DataTemplate dataTemplate = dataTemplateService.findDataTemplateByName(templateName);
		
			dataEventService.createDataEventForDateRange(dataTemplate.getTemplateId(),
				dataTemplate.getTemplateName(), businessDate.toLocalDate(), toDate.toLocalDate(), json);
			
			reprocessScheduled = Boolean.TRUE;
		}
		
		return reprocessScheduled;
	}
	
	@Override
	public void performReprocessingByPriority(Date businessDate,Date toDate, String acctNbr, String productId) {
		String templateName = Constants.YTD_REPROCESS_BY_PRIORITY;
		
		DataEventParameters parameters = createEventParameters(acctNbr, productId);
		String json = createJsonParameters(parameters);
		
		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}
		
		prepareDataForReprocessing(businessDate,toDate, parameters.getAccountNumber(), parameters.getProductId());
		
		DataTemplate dataTemplate = dataTemplateService.findDataTemplateByName(templateName);
		dataEventService.createDataEventForDateRange(dataTemplate.getTemplateId(),
				dataTemplate.getTemplateName(), businessDate.toLocalDate(), toDate.toLocalDate(), json);
			
	}


	@Override
	public void performReprocessingHftAccountByPriority(Date businessDate,Date toDate, String acctNbr, String productId) {
		String templateName = Constants.YTD_REPROCESS_HFT_BY_PRIORITY;
		
		DataEventParameters parameters = createEventParameters(acctNbr, productId);
		String json = createJsonParameters(parameters);
		
		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}
		
		boolean isTradeAccount = isFCTProcessingRequired(businessDate, toDate, parameters);
		
		log.info( " {} is a valid trade Account ? {} ,", parameters.toString(), isTradeAccount);
		
		if (isTradeAccount) {
			
			boolean isHFTAccount = isHFTAccountProcessRequired(parameters); 
			
			log.info( " {} is a valid HFT Account ? {} ,", parameters.toString(), isHFTAccount);
			
			if(isHFTAccount) {
				
				prepareDataForReprocessing(businessDate,toDate, parameters.getAccountNumber(), parameters.getProductId());
				
				DataTemplate dataTemplate = dataTemplateService.findDataTemplateByName(templateName);
				dataEventService.createDataEventForDateRange(dataTemplate.getTemplateId(),
						dataTemplate.getTemplateName(), businessDate.toLocalDate(), toDate.toLocalDate(), json);
			}
		}
					
	}


	private String getTemplateBasedOnAccountActivity(Date businessDate, Date toDate, String templateName,
			DataEventParameters parameters) {
		boolean isStckAccount = isStckProcessingRequired(businessDate, toDate, parameters);
		boolean isTradeAccount = isFCTProcessingRequired(businessDate, toDate, parameters);
		
		if (isTradeAccount) {
			boolean isHFTAccount = isHFTAccountProcessRequired(parameters); 
			
			if (!isStckAccount && !isHFTAccount) {
				templateName = Constants.YTD_REPROCESS_NO_HFT_STK;
			} else if (isStckAccount && !isHFTAccount) {
				templateName = Constants.YTD_JOB_REPROCESS_NO_HFT;
			}else if (!isStckAccount && isHFTAccount) {
				templateName = Constants.YTD_JOB_REPROCESS_NO_FCT_STK;
			}else if ( isStckAccount && isHFTAccount) {
				templateName = Constants.YTD_JOB_REPROCESS_NO_FCT;
			}
			
		}else {
			if (isStckAccount) {
				templateName = Constants.YTD_JOB_REPROCESS_NO_FCT_HFT;
			}else {
				templateName = null;
			}
		}
		return templateName;
	}


	private boolean isStckProcessingRequired(Date businessDate, Date toDate, DataEventParameters parameters) {
		boolean isStckAccount = Boolean.TRUE;
		int count = 0;
		
		if(parameters.getProductId() > 0) {
			count = stockActivityRepository.isStockAvailableAccountProduct(parameters.getAccountNumber(), 
							parameters.getProductId(), businessDate, toDate);
		}else {
			count = stockActivityRepository
					.isStockAvailableAccount(parameters.getAccountNumber(), businessDate, toDate);
		}
		 if (count == 0) {
			 isStckAccount = Boolean.FALSE;
		 }
		return isStckAccount;
	}

	
	private boolean isFCTProcessingRequired(Date businessDate, Date toDate, DataEventParameters parameters) {
		boolean isTradeAccount = Boolean.TRUE;
		int count = 0;
		
		if(parameters.getProductId() > 0) {
			count = fctActivityRepository.isFCTTradePresentForAccountProduct(parameters.getAccountNumber(), 
							parameters.getProductId(), businessDate, toDate);
		}else {
			count = fctActivityRepository
					.isFCTTradePresentForAccount(parameters.getAccountNumber(), businessDate, toDate);
		}
		 if (count == 0) {
			 isTradeAccount = Boolean.FALSE;
		 }
		return isTradeAccount;
	}


	private boolean isHFTAccountProcessRequired(DataEventParameters parameters) {
		boolean isHFTAccount = Boolean.TRUE;
		char isHft = accountRepository.isHFTAccount(parameters.getAccountNumber());
		  if(isHft == 'N') {
			 isHFTAccount = Boolean.FALSE;
		  }
		return isHFTAccount;  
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

	@Override
	public void clearTaxlots(Date businessDate, Date toDate, String acctNbr, String productId) {

		DataEventParameters parameters = createEventParameters(acctNbr, productId);
	
		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}
		
		prepareDataForReprocessing(businessDate, toDate, parameters.getAccountNumber(),
				parameters.getProductId());


	}

	@Override
	public void clearTaxlotsPP(Date businessDate, Date toDate, String acctNbr, String productId) {

		DataEventParameters parameters = createEventParameters(acctNbr, productId);

		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}

		prepareDataForReprocessingPP(businessDate, toDate, parameters.getAccountNumber(),
				parameters.getProductId());


	}

	@Override
	public boolean performReprocessingPP(Date businessDate, Date toDate, String acctNbr, String productId) {

		boolean reprocessScheduled = Boolean.FALSE;

		String templateName = Constants.YTD_REPROCESS_PP;

		DataEventParameters parameters = createEventParameters(acctNbr, productId);
		String json = createJsonParameters(parameters);

		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}

		prepareDataForReprocessingPP(businessDate,toDate, parameters.getAccountNumber(), parameters.getProductId());

		if(!ALL.equals(parameters.getAccountNumber())) {

			templateName = getTemplateBasedOnAccountActivity(businessDate, toDate,
					templateName, parameters);
		}

		if (templateName != null) {
			DataTemplate dataTemplate = dataTemplateService.findDataTemplateByName(templateName);

			dataEventService.createDataEventForDateRange(dataTemplate.getTemplateId(),
					dataTemplate.getTemplateName(), businessDate.toLocalDate(), toDate.toLocalDate(), json);

			reprocessScheduled = Boolean.TRUE;
		}

		return reprocessScheduled;
	}

	@Override
	public void performReprocessingByPriorityPP(Date businessDate,Date toDate, String acctNbr, String productId) {
		String templateName = Constants.YTD_REPROCESS_BY_PRIORITY_PP;

		DataEventParameters parameters = createEventParameters(acctNbr, productId);
		String json = createJsonParameters(parameters);

		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}

		prepareDataForReprocessingPP(businessDate,toDate, parameters.getAccountNumber(), parameters.getProductId());

		DataTemplate dataTemplate = dataTemplateService.findDataTemplateByName(templateName);
		dataEventService.createDataEventForDateRange(dataTemplate.getTemplateId(),
				dataTemplate.getTemplateName(), businessDate.toLocalDate(), toDate.toLocalDate(), json);

	}


	@Override
	public void performReprocessingHftAccountByPriorityPP(Date businessDate,Date toDate, String acctNbr, String productId) {
		String templateName = Constants.YTD_REPROCESS_HFT_BY_PRIORITY_PP;

		DataEventParameters parameters = createEventParameters(acctNbr, productId);
		String json = createJsonParameters(parameters);

		if(toDate == null ) {
			toDate = dateRepository.findLastBusinessDate();
		}

		boolean isTradeAccount = isFCTProcessingRequired(businessDate, toDate, parameters);

		log.info( " {} is a valid trade Account ? {} ,", parameters.toString(), isTradeAccount);

		if (isTradeAccount) {

			boolean isHFTAccount = isHFTAccountProcessRequired(parameters);

			log.info( " {} is a valid HFT Account ? {} ,", parameters.toString(), isHFTAccount);

			if(isHFTAccount) {

				prepareDataForReprocessingPP(businessDate,toDate, parameters.getAccountNumber(), parameters.getProductId());

				DataTemplate dataTemplate = dataTemplateService.findDataTemplateByName(templateName);
				dataEventService.createDataEventForDateRange(dataTemplate.getTemplateId(),
						dataTemplate.getTemplateName(), businessDate.toLocalDate(), toDate.toLocalDate(), json);
			}
		}

	}

	@Override
	public void prepareDataForReprocessingPP(Date businessDate,Date toDate, String acctNbr, Long productId) {

		taxlots.prepareForReprocessingPP(businessDate,toDate, acctNbr, productId);
	}


}
