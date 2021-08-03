package com.cantor.cfsecured.datahub.pbtrade.dao;

import java.sql.Date;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import com.cantor.cfsecured.datahub.pbtrade.model.IntraTaxlots;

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
	@Query(nativeQuery=true, value="{CALL PrepareReprocessData(:businessDate, :acctNbr, :productId)}")
	void prepareForReprocessing(@Param("businessDate")Date businessDate,@Param("acctNbr") String acctNbr, @Param("productId") String productId);
}
