package com.cantor.cfsecured.datahub.pbtrade.controller;

import java.sql.Date;

import javax.mail.MessagingException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlotsRecon;
import com.cantor.cfsecured.datahub.pbtrade.service.EmailNotificationService;
import com.cantor.cfsecured.datahub.pbtrade.service.IntraTaxlotsService;
import com.cantor.cfsecured.datahub.pbtrade.service.ReprocessorService;
import com.cantor.cfsecured.datahub.service.DataEventService;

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
		
		boolean validDate = dataEventService.checkIfProcessingForValidDate(businessDate);
		String message = "SUCCESS";
		if(validDate) {
			this.dataEventService.createDataEvent("DTD_JOB", businessDate.toLocalDate(), "EOD", null);
		}else {
			message  = " Cannot process older dates ; use the alternative api";
		}
		
		
		return message;
	}
	
	@RequestMapping(value = "/trigger/dtdPrevious", method = RequestMethod.GET)
	public String triggerPreviousDayJob(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - triggering DTD job for {}", businessDate);
		
		String message = "SUCCESS";
		this.dataEventService.createDataEvent("DTD_JOB", businessDate.toLocalDate(), "EOD", null);
	
		
		return message;
	}
	
	
	@RequestMapping(value = "/trigger/reprocess", method = RequestMethod.GET)
	public String triggerReprocessJob(@RequestParam("fromDate") Date fromDate,
			@RequestParam("toDate") Date toDate,
			@RequestParam("AcctNbr") String acctNbr, @RequestParam("ProductId") String productId) {

		log.info("taxlots - reprocess DTD job for {}", fromDate);
		
		boolean isSuccess = reprocessorService.performReprocessing(fromDate, toDate, acctNbr, productId);	
		
		String message = StringUtils.EMPTY;
		
		if(isSuccess) {
			message = "SUCCESS";
		}else {
			message = "Cannot schedule reprocess for the given input ";
		}
		
		return message;
	}
	
	@RequestMapping(value = "/trigger/reprocessByPriority", method = RequestMethod.GET)
	public String reprocessByTransactionPriority(@RequestParam("fromDate") Date fromDate,
			@RequestParam("toDate") Date toDate,
			@RequestParam("AcctNbr") String acctNbr, @RequestParam("ProductId") String productId) {

		log.info("taxlots - reprocess YTD job based on prirority for {}", fromDate);
		
		reprocessorService.performReprocessingByPriority(fromDate, toDate, acctNbr, productId);	
		
		String message = "SUCCESS";
		
		
		return message;
	}


	@RequestMapping(value = "/trigger/reprocessHftByPriority", method = RequestMethod.GET)
	public String reprocessHftByTransactionPriority(@RequestParam("fromDate") Date fromDate,
			@RequestParam("toDate") Date toDate,
			@RequestParam("AcctNbr") String acctNbr, @RequestParam("ProductId") String productId) {

		log.info("taxlots - reprocess YTD job based on prirority for Hft account on {}", fromDate);
		
		reprocessorService.performReprocessingHftAccountByPriority(fromDate, toDate, acctNbr, productId);	
		
		String message = "SUCCESS";
		
		
		return message;
	}
	
	@RequestMapping(value = "/trigger/clearTaxlots", method = RequestMethod.GET)
	public String clearTaxlots(@RequestParam("fromDate") Date fromDate,
			@RequestParam("toDate") Date toDate,
			@RequestParam("AcctNbr") String acctNbr, @RequestParam("ProductId") String productId) {

		log.info("taxlots - from clear taxlots  {}", fromDate);
		
		reprocessorService.clearTaxlots(fromDate, toDate, acctNbr, productId);	
		
		String message = "SUCCESS";
		
		
		return message;
	}

	@RequestMapping(value = "/trigger/dtdPP", method = RequestMethod.GET)
	public String triggerDailyJobPP(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - triggering DTD job PP for {}", businessDate);

		boolean validDate = dataEventService.checkIfProcessingForValidDate(businessDate);
		String message = "SUCCESS";
		if(validDate) {
			this.dataEventService.createDataEvent("DTD_JOB_PP", businessDate.toLocalDate(), "EOD", null);
		}else {
			message  = " Cannot process older dates ; use the alternative api";
		}


		return message;
	}

	@RequestMapping(value = "/trigger/dtdPreviousPP", method = RequestMethod.GET)
	public String triggerPreviousDayJobPP(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - triggering DTD job PP for {}", businessDate);

		String message = "SUCCESS";
		this.dataEventService.createDataEvent("DTD_JOB_PP", businessDate.toLocalDate(), "EOD", null);


		return message;
	}

	@RequestMapping(value = "/trigger/clearTaxlotsPP", method = RequestMethod.GET)
	public String clearTaxlotsPP(@RequestParam("fromDate") Date fromDate,
							   @RequestParam("toDate") Date toDate,
							   @RequestParam("AcctNbr") String acctNbr, @RequestParam("ProductId") String productId) {

		log.info("taxlots - from clear taxlots PP  {}", fromDate);

		reprocessorService.clearTaxlotsPP(fromDate, toDate, acctNbr, productId);

		String message = "SUCCESS";

		return message;
	}

	@RequestMapping(value = "/trigger/reprocessByPriorityPP", method = RequestMethod.GET)
	public String reprocessByTransactionPriorityPP(@RequestParam("fromDate") Date fromDate,
												 @RequestParam("toDate") Date toDate,
												 @RequestParam("AcctNbr") String acctNbr, @RequestParam("ProductId") String productId) {

		log.info("taxlots - reprocess YTD job PP based on prirority for {}", fromDate);

		reprocessorService.performReprocessingByPriorityPP(fromDate, toDate, acctNbr, productId);

		String message = "SUCCESS";

		return message;
	}

	@RequestMapping(value = "/trigger/reprocessHftByPriorityPP", method = RequestMethod.GET)
	public String reprocessHftByTransactionPriorityPP(@RequestParam("fromDate") Date fromDate,
													@RequestParam("toDate") Date toDate,
													@RequestParam("AcctNbr") String acctNbr, @RequestParam("ProductId") String productId) {

		log.info("taxlots - reprocess YTD job PP based on prirority for Hft account on {}", fromDate);

		reprocessorService.performReprocessingHftAccountByPriorityPP(fromDate, toDate, acctNbr, productId);

		String message = "SUCCESS";

		return message;
	}
	
}
