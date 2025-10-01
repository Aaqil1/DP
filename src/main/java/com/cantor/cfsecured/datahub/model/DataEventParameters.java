package com.cantor.cfsecured.datahub.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataEventParameters {

	
	@JsonProperty("accountNumber")
	private String accountNumber;
	
	@JsonProperty("productId")
	private Long productId;
	
	@JsonProperty("fromDate")
	private LocalDate fromDate;
	
	@JsonProperty("toDate")
	private LocalDate toDate;

	@JsonProperty("entity")
	private String entity;
}
