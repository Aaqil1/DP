package com.cantor.cfsecured.datahub.model.persistent;


import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity(name="OCCPriceProduct")
@Table(name="Product")
public class OCCPriceProduct implements Serializable {


    /**
     *
     */
    private static final long serialVersionUID = -4632802147569332804L;

    @Id
    @GeneratedValue(strategy=GenerationType.TABLE, generator = "product_generator")
    @SequenceGenerator(name="product_generator", sequenceName = "seqproductid",allocationSize=1)
    @Column(name = "productid",insertable = false, updatable = false)
    private Long productID;


    @Column(name = "secid")
    private String secID;

    @Column(name = "sourcename")
    private String sourceName;

    @Column(name = "sourcetype")
    private String sourceType;

    @Column(name = "assetclasstype")
    //@Column(name = "asset_class_type")
    private String assetClassType;

    @Column(name = "longsecurityname")
    private String longSecurityName;

    @Column(name = "cusip")
    private String cusip;

    @Column(name = "cins")
    private String cins;

    @Column(name = "underlyingcins")
    private String underlyingCINS;

    @Column(name = "quickcode")
    private String quickCode;

    @Column(name = "sedol")
    private String sedol;

    @Column(name = "isin")
    private String isin;

    @Column(name = "symbol")
    private String symbol;

    @Column(name = "bloombergticker")
    private String bloombergTicker;

    @Column(name = "underlyingbloombergticker")
    private String underlyingBloombergTicker;

    @Column(name = "underlyingcusip")
    private String underlyingCusip;

    @Column(name = "underlyingsedol")
    private String underlyingSedol;

    @Column(name = "underlyingisin")
    private String underlyingISIN;

    @Column(name = "underlyingsymbol")
    private String underlyingSymbol;

    @Column(name = "underlyingriccode")
    private String underlyingRICCode;

    @Column(name = "underlyingquickcode")
    private String underlyingQuickCode;

    @Column(name = "riccode")
    private String ricCode;

    @Column(name = "securitysubtype")
    private String securitySubType;

    @Column(name = "issuecountry")
    private String issueCountry;

    @Column(name = "issuercountry")
    private String issuerCountry;

    @Column(name = "industrytype")
    private String industryType;

    @Column(name = "industrysubtype")
    private String industrySubType;

    @Column(name = "moodysrating")
    private String moodysRating;

    @Column(name = "fitchrating")
    private String fitchRating;

    @Column(name = "ismarginable")
    private String isMarginable;

    @Column(name = "legalentity")
    private String legalEntity;

    @Column(name = "dtceligible")
    private String dtcEligible;

    @Column(name = "lastsrcmoddate")
    private String lastSrcModDate;

    @Column(name = "stripflag")
    private String stripFlag;

    @Column(name = "commoncode")
    private String commonCode;

    @Column(name = "shortdesc")
    private String shortDesc;

    @Column(name = "globalid")
    private String globalId;

    @Column(name = "marketsectordes")
    private String marketSectorDes;

    @Column(name = "industrysector")
    private String industrySector;

    @Column(name = "industrygroup")
    private String industryGroup;

    @Column(name = "industrysubgroup")
    private String industrySubgroup;

    @Column(name = "broadridgesecuritytype")
    private String broadridgeSecurityType;

    @Column(name = "securitytyp")
    private String securityTyp;

    @Column(name = "securityclass")
    private String securityClass;

    @Column(name = "securitytyp2")
    private String securityTyp2;

    @Column(name = "micexchcode")
    private String micExchCode;

    @Column(name = "broadridgeproductid")
    private String broadridgeProductID;

    @Column(name = "securitytypedef")
    private String securityTypeDef;

    @Column(name = "primaryexchangecode")
    private String primaryExchangeCode;

    @Column(name = "primaryexchangedesc")
    private String primaryExchangeDesc;

    @Column(name = "securityissueccy")
    private String securityIssueCCY;

    @Column(name = "usmarginableflag")
    private String usMarginableFlag;

    @Column(name = "pricingfactor")
    private Float pricingFactor;

    @Column(name = "optionputcallind")
    private String optionPutCallInd;

    @Column(name = "optionstrikeprice")
    private Float optionStrikePrice;

    @Column(name = "optionexpdate")
    private String optionExpDate;

    @Column(name = "SECEligible")
    private String secEligible;

    @Column(name = "wrtexpdate")
    private String wrtExpDate;

    @Column(name = "mtgttyp")
    private String mtgTyp;

    @Column(name = "dtcregistered")
    private String dtcRegistered;

    @Column(name = "idbbsecurity")
    private Float idBbSecurity;

    @Column(name = "idbbconnect")
    private Float idBbConnect;

    @Column(name = "idbbparentco")
    private Float idBbParentCo;

    @Column(name = "idbbprimsecurityflag")
    private String idBbPrimSecurityFlag;

    @Column(name = "idsedol2")
    private String idSedol2;

    @Column(name = "industrygroupnum")
    private Float industryGroupNum;

    @Column(name = "industrysectornum")
    private Float industrySectorNum;

    @Column(name = "industrysubgroupnum")
    private Float industrySubgroupNum;

    @Column(name = "marketstatus")
    private String marketStatus;

    @Column(name = "secrestrict")
    private Integer secRestrict;

    @Column(name = "sedol1countryiso")
    private String sedol1CountryIso;

    @Column(name = "sedol2countryiso")
    private String sedol2CountryIso;

    @Column(name = "idbbcompany")
    private Float idBbCompany;

    @Column(name = "exchcode")
    private String exchCode;

    @Column(name = "ticker")
    private String ticker;

    @Column(name = "sector")
    private String sector;

    @Column(name = "snpratingshort")
    private String snpRatingShort;

    @Column(name = "snpratinglong")
    private String snpRatingLong;

    @Column(name = "daycountname")
    private String dayCountName;

    @Column(name = "deliverytype")
    private String deliveryType;

    @Column(name = "preferredid")
    private String preferredID;

    @Column(name = "preferredidtype")
    private String preferredIDType;

    @Column(name = "lastupddate")
    private Date lastUpdDate=new Date();

    @Column(name = "underlyingsecid")
    private String underlyingSecID;

    @Column(name = "riskcountry")
    private String riskCountry;

    @Column(name = "iscompanyprivate")
    private String isCompanyPrivate;

    @Column(name = "collateralGrade")
    private String collateralGrade ;

    @Column(name = "BBMarketStatus")
    private String bbMarketStatus;

    @Column(name = "BBExchCode")
    private String bbExchCode;


}