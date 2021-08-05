package com.cantor.cfsecured.datahub.pbtrade.dao;

import java.sql.Date;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.pbtrade.model.FctStockActivity;
import com.cantor.cfsecured.datahub.utils.SQLUtils;

@Repository
public interface StockActivityRepository extends CrudRepository<FctStockActivity, Long> {

	
	@Query (nativeQuery=true, value = SQLUtils.IS_STOCK_AVAILABLE_ACCOUNT)
	int isStockAvailableAccount(String accountNumber, Date fromDate, Date toDate);
	
	@Query (nativeQuery=true, value = SQLUtils.IS_STOCK_AVAILABLE_ACCOUNT_PRODUCT)
	int isStockAvailableAccountProduct(String accountNumber,long productId, Date fromDate, Date toDate);

}
