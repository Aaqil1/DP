package com.cantor.cfsecured.datahub.benchmark.model;

import java.util.List;

public class Benchmarkinfo {
	
	private List<BenchmarkDefinition> benchmarkdefinition;
	
	private List<BenchmarkRateValue> benchmarkRateValue;

	public List<BenchmarkDefinition> getBenchmarkdefinition() {
		return benchmarkdefinition;
	}

	public void setBenchmarkdefinition(List<BenchmarkDefinition> benchmarkdefinition) {
		this.benchmarkdefinition = benchmarkdefinition;
	}

	public List<BenchmarkRateValue> getBenchmarkRateValue() {
		return benchmarkRateValue;
	}

	public void setBenchmarkRateValue(List<BenchmarkRateValue> benchmarkRateValue) {
		this.benchmarkRateValue = benchmarkRateValue;
	}

	
	

}
