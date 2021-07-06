package com.cantor.cfsecured.datahub.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.cantor.cfsecured.datahub.model.BusinessDayDim;



public interface BuisnessDateRepository extends CrudRepository<BusinessDayDim, Integer> {

	
	@Query(nativeQuery = true, value = "SELECT convert(varchar(10),[KNOWDATE],23) KnowDate FROM CPS_RDS.dbo.BusinessDayDim where ActiveInd=?1")
	String findByActiveNd(String activeInd);
	
	@Query(nativeQuery=true, value="SELECT CONVERT(VARCHAR(10),DATEADD(DD, DATEDIFF(DD, 0, ?1), -1),120)")
	String getPreviousDate(String knowDate);
}
