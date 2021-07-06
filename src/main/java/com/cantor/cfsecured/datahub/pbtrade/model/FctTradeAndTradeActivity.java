package com.cantor.cfsecured.datahub.pbtrade.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @ToString
public class FctTradeAndTradeActivity {

	private String acctNbr;
	private String brokerID;
	private String quantity;
	private String price;
	private String tradeDate;
	private String netAmount;
	private String transactionDescription;
	private String tradeStatus;
	private String symbol;
	private String optionPutCallInd;
	private String optionExpDate;
	private String optionStrikePrice;
	private String optionCode;
	private String tradeId;
	private String internalId;
	private String transactionTypeCode;
	private String entryDate;
	
	
}
