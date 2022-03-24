package com.cantor.cfsecured.datahub.model;

import java.time.LocalTime;

import lombok.Data;


@Data
public class SpacShares {


    private int id;
    private String spacId;
    private String newTicker;
    private String issuerName;
    private String cantorCoverage;
    private String unitTicker;
    private String commonTicker;
    private String warrantTicker;
    private String rightsTicker;
    private String status;
    private String ipoPricingDate;
    private String anticipatedVoteDate;
    private Double commonIssueRatio;
    private Double warrantIssueRatio;
    private Double rightsIssueRatio;
    private String warrantExpiryDate;
    private Double warrantStrike;
    private String targetGeography;
    private String targetIndustry;
    private String targetSubSector;
    private String initialSpacExpiration;
    private String spacExtended;
    private String lastReportedCitDate;
    private Double lastReportedCitPerShare;
    private Double citThroughToday;
    private Double fpaPrice;
    private Double tickerPriceCommon;
    private Double tickerPriceRight;
    private Double tickerPriceUnit;
    private Double tickerPriceWarrant;
    private String underwriterRanking;
    private String sectorRanking;
    private Long remainingShareCount;
    private String currentTerminalDate;

}
