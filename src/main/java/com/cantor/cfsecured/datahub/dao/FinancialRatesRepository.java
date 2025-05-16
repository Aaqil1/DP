package com.cantor.cfsecured.datahub.dao;

import java.sql.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.model.FinancingRates;
import com.cantor.cfsecured.datahub.utils.SQLUtils;

@Repository
public interface FinancialRatesRepository extends CrudRepository<FinancingRates, Long>{
	
	@Query (nativeQuery=true, value = SQLUtils.GET_FINANCIAL_RATES_CONFIG_EOD)
	 List<Object[]> getAbfConfigUpdateEOD(Date date, List<String> entity);

}
