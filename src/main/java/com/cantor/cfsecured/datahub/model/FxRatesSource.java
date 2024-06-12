package com.cantor.cfsecured.datahub.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FxRatesSource {

	private String updateDt;
	private Boolean isActive;
	private String vendorTicker;
	private String baseCcy;
	private String vendor;
	private String quoteCcy;
	private String periodType;
	private String tradeZoneType;
	private BigDecimal rate;
	private String rateDate;
	private Boolean isInverseQuoted;

}
