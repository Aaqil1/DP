package com.cantor.cfsecured.datahub.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataEventParameters {

	
	@JsonProperty("accountNumber")
	private String accountNumber;
	
	@JsonProperty("productId")
	private String productId;
}
