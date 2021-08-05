package com.cantor.cfsecured.datahub.pbtrade.dao;

import java.sql.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.pbtrade.model.FctTradeActivity;
import com.cantor.cfsecured.datahub.pbtrade.model.FctTradeAndTradeActivity;
import com.cantor.cfsecured.datahub.utils.SQLUtils;

@Repository
public interface FctTradeActivityRepository extends JpaRepository<FctTradeActivity, Long> {

	/*
	 * below query is to join FCT_TRade_Activity as well
	 * @Query(nativeQuery = true, value = "SELECT fctt.AcctNbr,fctt.BrokerID,fctt.Quantity,fctt.Price,fctt.TradeDate, fctt.NetAmount,fctt.TradeStatus,prod.Symbol,prod.OptionPutCallInd,prod.OptionExpDate,prod.OptionStrikePrice FROM "
			+ " CPS_DW.dbo.FCT_TRADE fctt JOIN  CPS_RDS.dbo.Product prod " + 
			"  ON (fctt.ProductDimID = prod.ProductID) where prod.AssetClassType = 'Listed Derivatives' and  fctt.TradeDate = ?1")*/
	
	@Query(nativeQuery = true, value = "Select fctta.AcctNbr,fctt.BrokerID,fctta.Quantity,fctta.Price,fctta.TradeDate,fctta.NetAmount,"
			+ "typ.TransactionDescription,"
			+ "prod.Symbol,prod.OptionPutCallInd,prod.OptionExpDate,prod.OptionStrikePrice,fctta.TradeTypeCode,fctta.TranRefID,fctta.InternalID, fctta.EntryDate"
			+ " FROM [CPS_DW].[dbo].[FCT_TRADE_ACTIVITY] fctta LEFT OUTER JOIN [CPS_DW].[dbo].[FCT_TRADE] fctt  on fctta.TranRefID=fctt.Tradeid"  
			+ " LEFT OUTER JOIN CPS_RDS..CSLTradeTypeXref  typ on fctta.TradeTypeCode=typ.TransactionType and typ.Source='P3'"  
			+ " JOIN  [CPS_RDS].[dbo].[Product] prod ON (fctt.ProductDimID = prod.ProductID)"  
			+ " where prod.AssetClassType = 'Listed Derivatives' and  fctta.ClientVisible='Y' and fctt.TradeDate = ?1")
	List<Object[]> getTradeDetails(String tradeDate);
	
	
	@Query(nativeQuery = true, value = SQLUtils.IS_FCT_TRADE_ACCOUNT)
	int isFCTTradePresentForAccount(String accountNbr, Date fromDate, Date toDate);

	@Query(nativeQuery = true, value = SQLUtils.IS_FCT_TRADE_ACCOUNT_PRODUCT)
	int isFCTTradePresentForAccountProduct(String accountNbr,Long productId, Date fromDate, Date toDate);


}
