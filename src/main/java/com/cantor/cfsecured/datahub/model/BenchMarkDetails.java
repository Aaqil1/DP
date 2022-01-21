package com.cantor.cfsecured.datahub.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BenchMarkDetails {
	
	private String businessDate;
	private Integer benchmarkDefinitionId;
	private String defActive;
	private String currency;
	private String longName;
	private String shortName;
	private double value;
	private String loadTime; 
	private Integer defId;
	
}
