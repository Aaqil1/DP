package com.cantor.cfsecured.datahub.benchmark.service;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.benchmark.model.Benchmarkinfo;

@Service
public interface BenchMarkService  {
	
	Benchmarkinfo loadBenchmarkDetails();

}
