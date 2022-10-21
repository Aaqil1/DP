package com.cantor.cfsecured.datahub.dao;

import java.sql.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.cantor.cfsecured.datahub.model.BusinessDayDim;



public interface BuisnessDateRepository extends CrudRepository<BusinessDayDim, Integer> {

	
	@Query(nativeQuery = true, value = "SELECT convert(varchar(10),[KNOWDATE],23) KnowDate FROM CPS_RDS.dbo.BusinessDayDim where ActiveInd=?1")
	String findByActiveNd(String activeInd);
	
	@Query(nativeQuery=true, value="SELECT CONVERT(VARCHAR(10),DATEADD(DD, DATEDIFF(DD, 0, ?1), -1),120)")
	String getPreviousDate(String knowDate);
	
	@Query(nativeQuery = true, value = " SELECT DISTINCT CAST(KnowDate AS DATE) FROM CPS_RDS..BusinessDayDim "
			+ " WHERE KnowDate BETWEEN ?1 AND "
			+ " (SELECT DISTINCT CAST(KnowDate AS DATE) FROM CPS_RDS..BusinessDayDim "
			+ " WHERE ActiveInd ='Y') "
			+ " ORDER BY CAST(KnowDate AS DATE) ")
	List<Date> findAllBusinessDaysTillDate (Date fromDate);
	
	@Query(nativeQuery = true , value = "SELECT CAST( MAX (KnowDate) AS DATE)FROM CPS_RDS..BusinessDayDim WHERE ActiveInd ='N'")
	Date findLastBusinessDate();
	
	@Query(nativeQuery = true, value = "SELECT CAST (KnowDate AS DATE) FROM CPS_RDS.dbo.BusinessDayDim where ActiveInd=?1")
	Date findKnowdateByActiveNd(String activeInd);
}
