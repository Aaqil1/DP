package com.cantor.cfsecured.datahub.pbtrade.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name="FCT_STK_ACTIVITY")
@Table(name="FCT_STK_ACTIVITY")
@Getter @Setter @ToString
public class FctStockActivity implements Serializable {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="StockActivityID")
	private Long stockActivityID;
	
	@Column(name="AcctDimID")
	private String acctDimID;
	
	@Column(name="AcctNbr")
	private String acctNbr;
	
	@Column(name="AcctType")
	private char acctType;
	
	@Column(name = "ActivityDate")
	private Date activityDate;
	
	@Column(name = "Currency")
	private char currency;
	
	@Column(name="CertNbr")
	private String certNbr;
	
	@Column(name = "ContraAcctNbr")
	private String ContraAcctNbr;
	
	@Column(name = "ContraCurrency")
	private char contraCurrency;
	
	@Column(name = "ProductDimID")
	private Long productDimID;
	
	@Column(name = "SrcSecID")
	private String rcSecID;
	
	@Column(name = "DtcNbr")
	private char dtcNbr;
	
	@Column(name = "EntryDate")
	private Date entryDate;
	
	@Column(name = "EntryType")
	private char entryType;
	
	@Column(name = "ActivityType")
	private String activityType;
	
	@Column(name = "FirmNbr")
	private char firmNbr;
	
	@Column(name = "LocLocation")
	private char locLocation;
	
	@Column(name = "LocMemo")
	private char locMemo;
	
	@Column(name = "OptionCloseInd")
	private char optionCloseInd;
	
	@Column(name = "Quantity")
	private BigDecimal quantity;
	
	@Column(name = "SeqNbr")
	private int seqNbr;
	
	@Column(name = "SettleDate")
	private Date settleDate;
	
	@Column(name = "SmaChangeAmt")
	private BigDecimal smaChangeAmt;
	
	@Column(name = "SourceProgram")
	private String SourceProgram;
	
	@Column(name = "TSBasis")
	private char tSBasis;
	
	@Column(name = "TradeDate")
	private Date tradeDate;
	
	@Column(name = "TradeNbr")
	private String tradeNbr;
	
	@Column(name = "Trailer")
	private String trailer;
	
	@Column(name = "LastUpdate")
	private Date LastUpdate;
	
	@Column(name = "EntryDateTS")
	private Date entryDateTS;
	
	@Column(name = "IsVisible")
	private char isVisible;
	
	@Column(name = "IsBalanceMovement")
	private char isBalanceMovement;
	
	@Column(name = "DataEventID")
	private int dataEventID;
	
}
