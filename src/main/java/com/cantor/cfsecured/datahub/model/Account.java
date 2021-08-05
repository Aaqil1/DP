package com.cantor.cfsecured.datahub.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name = "Account")
@Table(name = "Account")
@Getter @Setter @ToString
public class Account implements Serializable{
	
	@Id
	@Column(name = "AcctID")
	private String acctId;
	
	@Column(name = "FundID")
	private String fundId;
	
	@Column(name = "AdminClientID")
	private String adminClientID;
	
	@Column(name = "BillID")
	private String billID;
	
	@Column(name = "AcctNbr")
	private String acctNbr;
	
	@Column(name = "FirmNbr")
	private String firmNbr;
	
	@Column(name = "Name")
	private String name;
	
	@Column(name = "ShortName")
	private String shortName;
	
	@Column(name = "Status")
	private String status;
	
	@Column(name = "Type")
	private String type;
	
	@Column(name = "DisplayName")
	private String displayName;
	
	@Column(name = "ShortCode")
	private String shortCode;
	
	@Column(name = "InventoryAccount")
	private String inventoryAccount;
	
	@Column(name = "BaseCcy")
	private String baseCcy;  
	
	@Column(name = "Redi")
	private char redi;
	
	@Column(name = "IsVisible")
	private char isVisible;
	
	@Column(name = "WireEnabled")
	private char WireEnabled;
	
	@Column(name = "TradeEnabled")
	private char tradeEnabled;
	
	@Column(name = "CapitalReq")
	private BigDecimal capitalReq;
	
	@Column(name = "Commcode")
	private String commCode;
	
	@Column(name = "CommFree")
	private String commFree;
		
	@Column(name = "Discretionary")
	private String discretionary;
	
	@Column(name = "IrsExempt")
	private String irsExempt;
	
	@Column(name = "MoneySweep")
	private String moneySweep;
	
	@Column(name = "RrNbr")
	private String rrNbr;
	
	@Column(name = "Office")
	private String office;
	
	@Column(name = "SftdlrFlag")
	private int sftdlrFlag;
	
	@Column(name = "SftdlrOffice")
	private String sftdlrOffice;
	
	@Column(name = "SftdlrrRnbr")
	private String sftdlrrRnbr;
	
	@Column(name = "DateClosed")
	private Date dateClosed;
	
	@Column(name = "DateOpened")
	private Date dateOpened;
	
	@Column(name = "DateRestored")
	private Date dateRestored;
	
	@Column(name = "LastUpdatedate")
	private Date lastUpdatedate;
	
	@Column(name = "Rowversion")
	private Timestamp Rowversion;
	
	@Column(name = "Custodian")
	private String Custodian;
	
	@Column(name = "BusinessIndicator")
	private String businessIndicator;
	
	@Column(name = "SBSMargin")
	private char sBSMargin;
	
	@Column(name = "OPT_LEVEL")
	private char optLEVEL;
	
	@Column(name = "IsHFT")
	private char isHFT;
	
	@Column(name = "PMIndicator")
	private String pMIndicator;
	
	@Column(name = "LoadAccruedInt")
	private String loadAccruedInt;
	
	@Column(name = "ClosingMethod")
	private String ClosingMethod;
	
}

