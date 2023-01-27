package com.cantor.cfsecured.datahub.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Data;

@Data
@Entity
public class FinancingRates {
	
	@Id
	private BigDecimal rateId;
	private String acctID;
	private String acctNbr;
	private String currency;
	private BigDecimal gradeId;
	private BigDecimal benchMarkId;
	private BigDecimal Spread;
	private LocalDateTime CreatedDttime;
	private String CreatedUser;
	private LocalDateTime LastModDate;
	private String LastModUser;
	private BigDecimal EffectiveStartDt;
	private BigDecimal EffectiveEndDt;
	private String Status;
	private char ActiveFlag;


}
