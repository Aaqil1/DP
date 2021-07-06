package com.cantor.cfsecured.datahub.model;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name = "Businessdaydim")
@Table(name = "Businessdaydim")
@Getter @Setter @ToString
public class BusinessDayDim {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "daydimid")
	int daydimid;
	
	@Column(name = "region")
	String region;
	
	@Column(name = "knowdate")
	Date knowDate;
	
	@Column(name = "cobdate")
	Date cobDate;
	
	@Column(name = "tradedate")
	Date TradeDate;
	
	@Column(name = "nexttradedate")
	Date nextTradeDate;
	
	@Column(name = "settledate")
	Date settleDate;
	
	@Column(name = "nextsettledate")
	Date nextSettleDate;
	
	@Column(name = "startintcycle")
	Date startIntCycle;
	
	@Column(name = "endintcycle")
	Date endIntCycle;
	
	@Column(name = "optionsettledate")
	Date OptionSettleDate;
	
	@Column(name = "holiday")
	char holiday;
	
	@Column(name = "fedfundrate")
	float fedFundRate;
	
	@Column(name = "activeind")
	char ActiveInd;
	
	@Column(name = "lastupdate")
	Date lastUpdDate;
}
