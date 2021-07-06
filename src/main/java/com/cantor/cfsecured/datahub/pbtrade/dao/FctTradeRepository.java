package com.cantor.cfsecured.datahub.pbtrade.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.pbtrade.model.FctTrade;

@Repository
public interface FctTradeRepository extends CrudRepository<FctTrade, Long> {

	@Query(nativeQuery=true, value="SELECT MAX(TradeId) FROM CPS_DW.dbo.FCT_TRADE fctt where fctt.FirmNbr = ?1 and SUBSTRING(fctt.InternalId, 2, 4) = ?2 and fctt.AcctNbr = ?3"
			+ " and fctt.Currency = ?4 and fctt.SettleDate = ?5 and fctt.TradeDate = ?6 and SUBSTRING(fctt.InternalId, 1, 1) = ?7"
			+ " and fctt.AcctType = ?8 and fctt.TradeType = ('PB_TRADE')")
	Long existTradeId(String firmNbr, String tranNbr, String acctNbr, String ccy,
			String settleFullDate, String tradeFullDate, String market, String acctType);
	
}
