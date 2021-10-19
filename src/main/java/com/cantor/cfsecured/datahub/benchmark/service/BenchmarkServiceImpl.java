package com.cantor.cfsecured.datahub.benchmark.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.cache.CacheManager;

import com.cantor.cfsecured.datahub.benchmark.dao.BenchmarkRateDefinitionRepository;
import com.cantor.cfsecured.datahub.benchmark.dao.BenchmarkRateValueRepository;
import com.cantor.cfsecured.datahub.benchmark.model.BenchmarkDefinition;
import com.cantor.cfsecured.datahub.benchmark.model.BenchmarkRateValue;
import com.cantor.cfsecured.datahub.benchmark.model.Benchmarkinfo;


public class BenchmarkServiceImpl implements BenchMarkService {

	private final BenchmarkRateDefinitionRepository definitionRepository;

	private final BenchmarkRateValueRepository valueRepository;

	public BenchmarkServiceImpl(final BenchmarkRateDefinitionRepository definitionRepository,
			final BenchmarkRateValueRepository valueRepository) {
		this.definitionRepository = definitionRepository;
		this.valueRepository = valueRepository;

	}

	@Override
	public Benchmarkinfo loadBenchmarkDetails() {

		Benchmarkinfo response = new Benchmarkinfo();

		final LocalDate localDate = LocalDate.now();

		// logic to connect with restTemplate using dataTemplate id from scheduler

		final List<BenchmarkDefinition> listDefinition = definitionRepository.searchRates();

		response.setBenchmarkdefinition(listDefinition);

		return response;

	}

}
