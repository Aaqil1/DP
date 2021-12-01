package com.cantor.cfsecured.datahub.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BvalPriceSource {
	private String PriceDate;
	private String ExchCode;
	private double PriceAsk;
	private Object PriceScore;
	private String BusinessDate;
	private double PriceLast;
	private double PriceBid;
	private boolean PriceDirtyClean;
	private String TradeCcy;
	private double PriceMid;
	private String ISIN;
	private String CUSIP;
	
	
	private String BLOOMBERG_COMMON_CODE;
	private String MASTER_SEC_ID;
	
	private double yield;
	private String PriceSource;
	
	private String Ccy;
	
	private double AccruedInterest;
	private String SEDOL;
	
	

	
	
	
	

	
	
	private String IssueCountry;
	
	
	
}
