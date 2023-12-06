package com.cantor.cfsecured.datahub.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OccPositionsSource {

	private String businessDate;

	@JsonProperty("Security_Symbol")
	private String securitySymbol;

	@JsonProperty("Security_Type")
	private String securityType;

	@JsonProperty("Current_Pos_Limit")
	private String currentPosLimit;

	@JsonProperty("Current_NearTerm_Limit")
	private String currentNearTermLimit;

}
