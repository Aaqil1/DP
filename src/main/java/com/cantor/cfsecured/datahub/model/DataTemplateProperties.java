package com.cantor.cfsecured.datahub.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataTemplateProperties {
	
	@JsonProperty("postProcessRequired")
	private char postProcessRequired;
	
	@JsonProperty("postProcessor")
	private String postProcessor;

	@JsonProperty("skipHeaders")
	private String skipHeaders;
	
	@JsonProperty("skipFooter")
	private String skipFooter;
}
