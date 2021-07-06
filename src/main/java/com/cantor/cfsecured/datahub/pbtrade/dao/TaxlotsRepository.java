package com.cantor.cfsecured.datahub.pbtrade.dao;

import java.math.BigInteger;
import java.sql.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlots;

@Repository
public interface TaxlotsRepository extends JpaRepository<EodTaxlots, Integer> 
{

	
	
	@Query(nativeQuery=true, value="Select Pricelast from CPS_RDS..PRICE  where Source = 'RISK' and businessDate= ?1 "
			+ " and lastupdDate= (select max(lastupdDate) from CPS_RDS..PRICE  where Source = 'RISK' and businessDate= ?1 ) ")
	BigInteger getPriceforOpenTaxlots(Date businessDate,Date bsnsDt);

}
