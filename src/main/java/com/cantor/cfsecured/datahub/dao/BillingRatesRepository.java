package com.cantor.cfsecured.datahub.dao;

import java.sql.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.cantor.cfsecured.datahub.model.BillingRates;
import com.cantor.cfsecured.datahub.utils.SQLUtils;

public interface BillingRatesRepository extends CrudRepository<BillingRates, Long> {

	@Query(nativeQuery = true, value = SQLUtils.GET_BILLING_RATES_CONFIG_EOD)
	List<Object[]> getTicketfeeConfigUpdateEOD(Date date, List<String> entity);
}
