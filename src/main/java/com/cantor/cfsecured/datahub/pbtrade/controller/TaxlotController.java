package com.cantor.cfsecured.datahub.pbtrade.controller;

import java.sql.Date;

import javax.mail.MessagingException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cantor.cfsecured.datahub.model.DataEventParameters;
import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlotsRecon;
import com.cantor.cfsecured.datahub.pbtrade.service.EmailNotificationService;
import com.cantor.cfsecured.datahub.pbtrade.service.IntraTaxlotsService;
import com.cantor.cfsecured.datahub.pbtrade.service.ReprocessorService;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@RequestMapping(value = "/taxlot")
@RestController
@Slf4j
public class TaxlotController {

	@Autowired
	private IntraTaxlotsService taxlotsService;

	@Autowired
	private EmailNotificationService emailNotificationService;

	@Autowired
	private DataEventService dataEventService;
	
	@Autowired
	private ReprocessorService reprocessorService;
	
	public static final String ALL = "ALL";

	@RequestMapping(value = "/update/intraprice", method = RequestMethod.GET)
	public void updateIntraPrice(@RequestParam("BusinessDate") Date businessDate) {
		log.info("EOD taxlots process starts!");
		log.info(" BusinessDate=" + businessDate);
		taxlotsService.updatePriceforOpenTaxlots(businessDate);
		log.info("Intra taxlots price updated successfully");
	}

	@RequestMapping(value = "/load/opentaxlots", method = RequestMethod.GET)
	public void loadAllOpenTaclots(@RequestParam("BusinessDate") Date businessDate) {
		log.info("EOD taxlots insertion process starts!");
		log.info(" BusinessDate=" + businessDate);
		taxlotsService.loadEodtaxlot(businessDate);

		log.info("All open taxlots loaded from Intra to EOD table successfully");
	}
	
	@RequestMapping(value = "/copy/intra-to-eod", method = RequestMethod.GET)
	public void copyOpenIntraTaxlotsToEod(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - copying intra to eod for {}", businessDate);
		this.taxlotsService.copyOpenIntraTaxlotsToEod(businessDate);
		log.info("taxlots - finished copying intra to eod for {}", businessDate);
	}

	@RequestMapping(value = "/EOD/recon", method = RequestMethod.GET)
	public void eodRecon(@RequestParam("BusinessDate") Date businessdate) {
		log.info(" BusinessDate=" + businessdate);
		Iterable<EodTaxlotsRecon> reconObj = taxlotsService.getTaxlotRecondiff(businessdate);
		int size = 0;
		for (EodTaxlotsRecon taxlot : reconObj) {
			if (taxlot.getReconStatus().equals("Extra"))
				size++;
		}
		log.info("Total records which are not matched as part of recon prcess : " + size);
		try {
			emailNotificationService.SendEmailwithMimeMessage(size, reconObj, businessdate);
		} catch (MessagingException e) {
			e.printStackTrace();
			log.error("Failed to send recon email", e);
		}

	}
	
	@RequestMapping(value = "/process/eod", method = RequestMethod.GET)
	public String processEod(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - starting EOD processing for {}", businessDate);
		this.updateIntraPrice(businessDate);
		this.copyOpenIntraTaxlotsToEod(businessDate);
		this.copyDerivedPosToEodTaxlots(businessDate);
		this.eodRecon(businessDate);
		log.info("taxlots - finished EOD processing for {}", businessDate);
		return "SUCCESS";
	}

	@RequestMapping(value = "/compute/dividend", method = RequestMethod.GET)
	public void computeDividendAccrual(@RequestParam("BusinessDate") Date businessDate) {
		log.info("Begin intra taxlots divident accrual computation ..");
		log.info(" BusinessDate=" + businessDate);
		taxlotsService.computeDividend(businessDate);

		log.info("Dividend update completed for intra taxlots .");
	}

	@RequestMapping(value = "/trigger/hft-trades-processing", method = RequestMethod.GET)
	public String triggerHftTradesProcessing(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - triggering hft trades processing for {}", businessDate);
		this.dataEventService.createDataEvent("HFT_Activities_FctIntraTaxlots", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}

	@RequestMapping(value = "/trigger/intra-trades-processing", method = RequestMethod.GET)
	public String triggerIntraTradesProcessing(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - triggering intra trades processing for {}", businessDate);
		this.dataEventService.createDataEvent("FctTradeActivity_To_FctIntraTaxlots", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}
	
	@RequestMapping(value = "/EOD/derivedPosition", method = RequestMethod.GET)
	public void copyDerivedPosToEodTaxlots(@RequestParam("BusinessDate") Date businessDate ) {
		log.info("Begin copying derived Positions to EOD table..");
		taxlotsService.copyFctIntraDerivedPos(businessDate);

		log.info("copying derived Positions to EOD table completed .");
	}

	@RequestMapping(value = "/trigger/stock-detail-processing", method = RequestMethod.GET)
	public String triggerStockDetailProcessing(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - triggering stock detail processing for {}", businessDate);
		this.dataEventService.createDataEvent("Stock_Activities_FctIntraTaxlots", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}

	@RequestMapping(value = "/trigger/baseline-processing", method = RequestMethod.GET)
	public String triggerBaselineProcessing(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - triggering baseline taxlots processing for {}", businessDate);
		this.dataEventService.createDataEvent("FctIntraTaxlotsBaseline", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}
	
	@RequestMapping(value = "/trigger/dtd", method = RequestMethod.GET)
	public String triggerDailyJob(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - triggering DTD job for {}", businessDate);
		this.dataEventService.createDataEvent("DTD_JOB", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}
	
	@RequestMapping(value = "/trigger/reprocess", method = RequestMethod.GET)
	public String triggerReprocessJob(@RequestParam("BusinessDate") Date businessDate,
			@RequestParam("AcctNbr") String acctNbr, @RequestParam("ProductId") String productId) {

		log.info("taxlots - reprocess DTD job for {}", businessDate);
		
		DataEventParameters parameters = createEventParameters(acctNbr, productId);
		
		reprocessorService.prepareDataForReprocessing(businessDate, parameters.getAccountNumber(), parameters.getProductId());
		
		this.dataEventService.createDataEvent("YTD_JOB_ReProcess", businessDate.toLocalDate(), "EOD", createJsonParameters(parameters));
		return "SUCCESS";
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
