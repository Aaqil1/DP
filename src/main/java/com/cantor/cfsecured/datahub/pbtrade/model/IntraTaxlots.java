package com.cantor.cfsecured.datahub.pbtrade.model;

import java.math.BigInteger;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name="FCT_Intra_TAXLOTS")
@Getter @Setter @ToString
public class IntraTaxlots {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id")
	private Integer Id;
	
	@Column(name="taxLotID")
	private String taxLotID;
	
	@Column(name="acctDimId")
	private String AcctDimId;
	
	@Column(name="acctNbr")
	private String AcctNbr;
	
	@Column(name="productDimId")
	private BigInteger ProductDimId;
	
	@Column(name="localCost")
	private Integer LocalCost;
	
	@Column(name="localUnitCost")
	private Integer LocalUnitCost;
	
	@Column(name="localPrice")
	private Integer LocalPrice;
	
	@Column(name="quantity")
	private Integer Quantity;
	
	@Column(name="currency")
	private String Currency;
	
	@Column(name="tradeDate")
	private java.sql.Date TradeDate;
	
	@Column(name="settleDate")
	private java.sql.Date settleDate;
	
	@Column(name="localAccrued")
	private Integer LocalAccrued;
	
	@Column(name="localAccruedInterest")
	private Integer LocalAccruedInterest;
	
	@Column(name="localDividend")
	private Integer LocalDividend;
	
	@Column(name="unrealizedFXGainLoss")
	private Integer UnrealizedFXGainLoss;
	
	@Column(name="unrealizedPriceGain")
	private Integer UnrealizedPriceGain;

	@Column(name="openCloseInd")
	private String OpenCloseInd;
	
	@Column(name="createDate")
	private java.util.Date CreateDate;
	
	@Column(name="LastModDate")
	private java.util.Date LastModDate;
	
	@Column(name="LongShortInd")
	private char LongShortInd;
	
	@Column(name="source")
	private String Source;
	
	private String sourceSecID;
	
}
