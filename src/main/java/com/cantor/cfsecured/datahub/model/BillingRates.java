package com.cantor.cfsecured.datahub.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity
public class BillingRates {
	@Id
	private Long rateId;

	private String acctNbr;

	private String unit;

	private String currency;

	private String depository;

	private String assetClass;

	private String securitySubType;

	private String repoTypeFlag;

	private Long unitMin;

	private Long unitMax;

	private BigDecimal rate;

	private Timestamp createDate;

	private Timestamp lastModDate;

	private LocalDate startDate;

	private LocalDate endDate;

	private String activeFlag;

	private String securitySubType2;

	private String tier;

}
