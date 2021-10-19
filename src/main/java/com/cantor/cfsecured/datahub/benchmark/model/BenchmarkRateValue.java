package com.cantor.cfsecured.datahub.benchmark.model;

import java.time.LocalTime;
import java.util.Date;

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
@Table(name="benchmark_rate_value")
@Getter @Setter @ToString
public class BenchmarkRateValue {
	
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id")
	private Integer Id;
	
	@Column(name="benchmarkDefinitionId")
	private Integer benchmarkDefinitionId;
	
	@Column(name="businessDate")
	private Date BusinessDate;
	@Column(name="loadTime")
	private LocalTime LoadTime;
	
	@Column(name="rateDate")
	private Date RateDate;
	
	@Column(name="value")
	private Integer Value;


}
