package com.cantor.cfsecured.datahub.pbtrade.dao;

import java.sql.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cantor.cfsecured.datahub.pbtrade.model.IntraTaxlots;
import com.cantor.cfsecured.datahub.pbtrade.model.StgGenTaxlots;

@Repository
public interface IntraTaxlotsRepository extends CrudRepository<IntraTaxlots, Integer>
{

	@Query(nativeQuery=true, value="Select * from CPS_DW..FCT_intra_TAXLOTS where (OpenCloseInd = 'Open' and ClientVisible='Y') or (OpenCloseInd = 'Close' and lastModdate= ?1)")
	Iterable<IntraTaxlots> findAllOpenTaxlotsbyDate(Date businessdate);
	
	@Transactional("activityTransactionManager")
	@Modifying
	@Query(nativeQuery=true, value="{CALL UpdateIntraTaxlotsLocalPrice(:businessdate)}")
	void updatePriceforOpenTaxlots(Date businessdate);
	
	
	@Transactional("activityTransactionManager")
	@Modifying
	@Query(nativeQuery=true, value="{CALL CPS_DW..ComputeDividendForTaxlots(:businessDate)}")
	void updateDividendForTaxlots(@Param("businessDate")Date businessdate);
	
	@Transactional("activityTransactionManager")
	@Modifying
	@Query(nativeQuery=true, value="{CALL CopyIntraTaxlotsToEod(:businessdate)}")
	void copyOpenIntraTaxlotsToEod(Date businessdate);
	
	@Transactional("activityTransactionManager")
	@Modifying
	@Query(nativeQuery=true, value="{CALL LoadDerivedPosTaxlotsToEod(:businessDate)}")
	void copyFctIntraDerivedPos(@Param("businessDate")Date businessDate);


	@Transactional("activityTransactionManager")
	@Modifying
	@Query(nativeQuery=true, value="{CALL PrepareReprocessData(:fromDate, :toDate, :acctNbr, :productId)}")
	void prepareForReprocessing(@Param("fromDate")Date fromDate,@Param("toDate")Date toDate, @Param("acctNbr") String acctNbr, @Param("productId") Long productId);

	@Transactional("activityTransactionManager")
	@Modifying
	@Query(nativeQuery=true, value="{CALL PrepareReprocessData_PP(:fromDate, :toDate, :acctNbr, :productId)}")
	void prepareForReprocessingPP(@Param("fromDate")Date fromDate,@Param("toDate")Date toDate, @Param("acctNbr") String acctNbr, @Param("productId") Long productId);
	

	
}
