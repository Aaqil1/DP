package com.cantor.cfsecured.datahub.benchmark.model;
import java.math.BigInteger;
import java.time.LocalTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name="benchmark_rate_definition")
@Getter @Setter @ToString
public class BenchmarkDefinition {

		@Id
		@GeneratedValue(strategy=GenerationType.IDENTITY)
		@Column(name="id")
		private Integer Id;
		
		@Column(name="active")
		private boolean Active;
		
		@Column(name="currency")
		private String Currency;
		
		@Column(name="shortName")
		private String ShortName;
		
		@Column(name="longName")
		private String LongName;
		
		@Column(name="sourceConfigLoadTime")
		private LocalTime SourceConfigLoadTime;
		
		@Column(name="sourceConfigRateProvider")
		private String sourceConfigRateProvider;
		
		@Column(name="sourceConfigCode")
		private String sourceConfigCode;
		
	
}
