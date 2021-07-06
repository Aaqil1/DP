package com.cantor.cfsecured.datahub.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.model.ETFClassification;

@Repository
public interface ETFSecuritiesRepository extends CrudRepository<ETFClassification, String> {
	
	@Query(nativeQuery=true, value="Select * from CPS_RDS.dbo.ETFClassification where etfId = ?1")
	Iterable<ETFClassification> findBySecurityId(String securityId);
	
	@Query(nativeQuery=true, value="Select * from CPS_RDS.dbo.ETFClassification")
	Iterable<ETFClassification> findAll();
	
	@Query(nativeQuery=true, value="delete from CPS_RDS.dbo.ETFSecurities")
	void deleteAll();

}
