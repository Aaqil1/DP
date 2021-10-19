package com.cantor.cfsecured.datahub.benchmark.dao;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cantor.cfsecured.datahub.benchmark.model.BenchmarkDefinition;
	
	@Transactional
	public interface BenchmarkRateDefinitionRepository extends JpaRepository<BenchmarkDefinition, Long> {

	    @Query("select def from BenchmarkDefinition def where def.active = true")
	    List<BenchmarkDefinition> searchRates();

}
