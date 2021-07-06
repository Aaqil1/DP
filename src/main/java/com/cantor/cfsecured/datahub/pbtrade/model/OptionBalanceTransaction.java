package com.cantor.cfsecured.datahub.pbtrade.model;

import org.springframework.stereotype.Component;

import lombok.Data;
@Component
@Data
public class OptionBalanceTransaction {
	
	private String tradeSource;
	private String action;
	private String transactionStatus;
	private String transactionState;
	private String createTimeStamp;
	private String modifiedTimeStamp;
	private String modificationCount;
	private String matchId;
	private String tradeId;
	private String client;
	private String brokerId;
	private String transactionType;
	private String tradeSubType;
	private String rptType;
	private String tradeTypeCode;
	private String tradeQuantity;
	private String tradePrice;
	private String tradeDate;
	private String entryDate;
	private String tradeOptionSymbol;
	private String tradeOptionExpDate;
	private String tradeOptionStrikePrice;
	private String currency;
	private String exchangeCode;
	private String tradeNetAmount;
	private String tradeBuySell;
	private String tradeOptionType;
	private String optionCode;
	private String modifiedBy;
	private String comments;
	private String orfFee;
	private String commision;
	private String occBrokerCode;
	private String otherFees;
	private String clearingMember;
	private String orderID;
	private String ctiCode;
	private String exchangeInstructions;
	private String spreadIndicator;
	private String exchangeAssignedTradeID;
	private String tradeCode;
	private String executingClearingFirm;
	private String cusip;

}

