package com.cantor.cfsecured.datahub.model;

import java.math.BigInteger;
import java.util.Date;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @ToString
public class Product {
	
	private BigInteger productSeqId;
	private BigInteger secSeq;
	private BigInteger sourceUniqSeq;
	private String longSecurityName;
	private BigInteger productID;
	private String cusip;
	private String cins;
	private String sedol;
	private String isin;
	private String bloombergTicker;
	private String preferredID;
	private String preferredIDType;
	private String srcSecurityType;
	private String securityType;
	private String securitySubType;
	private String primaryExchangeCode;
	private String securityIssueCCY;
	private String issueCountry;
	private String issuerCountry;
	private String dtcEligible;
	private Date lastSrcModDate;
	private String commonCode;
	private BigInteger masterSecId;
	private BigInteger secId;
	private String bbGlobalID;
	private String bbMarketSectorDes;
	private String bbIndustrySector;
	private String bbIndustryGroup;
	private String bbIndustrySubGroup; 
	private String broadRidgeSecurityType;
	private String bbSecurityType;
	private Date rowModdate;
	private String rowModuser;
	private String activeFlag;
}
