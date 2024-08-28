package com.cantor.cfsecured.datahub.dao;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.pbtrade.model.StgGenTaxlots;


@Repository
public interface StgGenTaxlotsRepository  extends CrudRepository<StgGenTaxlots, String>{
	
	
	@Query(nativeQuery=true, value=
			" select TaxLotID, (select AcctID from cps_rds..Account where AcctNbr = t.GenevaPortfolio) acctdimid, GenevaPortfolio AcctNbr, (select ProductID from cps_rds..product where SecID = t.SecID) ProductDimId,\r\n" + 
			"    CostLocal LocalCost, UnitCost LocalUnitCost, MarketPrice LocalPrice, Quantity, (select SecurityIssueCCY from cps_rds..product where SecID = t.SecID) Currency, LotDate TradeDate, SettleDate,\r\n" + 
			"    AccruedInterest AS  LocalAccruedInterest, AccruedDividend AS LocalDividend, UnrealizedFXBook AS UnrealizedFXGainLoss, UnrealizedPriceBook AS UnrealizedPriceGain, 'OPEN' OpenCloseInd ,"+
			"  case when Quantity > 0 then 'L' else 'S' end LongShortInd, "+
			"    InvestmentID SourceSecID " + 
			"  from CPS_ODS..STG_GEN_TAXLOTS t where  (TaxLotID like 'P2023%')\r\n" + 
			"  and LotDate <= '2020-12-31' "+
			"    and ( GenevaPortfolio = ?1)\r\n" + 
			"    and (0 = ?2 or (select ProductID from cps_rds..product where SecID = t.SecID) = ?2)\r\n" + 
			"  order by TradeDate, 1, AcctNbr, ProductDimId ")
	List<StgGenTaxlots> findAllHistoricGenTaxlots(String acctNbr, Long ProductId);
	
	@Query(nativeQuery=true, value=
			" select TaxLotID, (select AcctID from cps_rds..Account where AcctNbr = t.GenevaPortfolio) acctdimid, GenevaPortfolio AcctNbr, (select ProductID from cps_rds..product where SecID = t.SecID) ProductDimId,\r\n" + 
			"    CostLocal LocalCost, UnitCost LocalUnitCost, MarketPrice LocalPrice, Quantity, (select SecurityIssueCCY from cps_rds..product where SecID = t.SecID) Currency, LotDate TradeDate, SettleDate,\r\n" + 
			"    AccruedInterest LocalAccruedInterest, AccruedDividend LocalDividend, UnrealizedFXBook AS UnrealizedFXGainLoss, UnrealizedPriceBook AS UnrealizedPriceGain, 'OPEN' OpenCloseInd ,"+
			"  case when Quantity > 0 then 'L' else 'S' end LongShortInd, "+
			"    InvestmentID SourceSecID " + 
			"  from CPS_ODS..STG_GEN_TAXLOTS t where  (TaxLotID like 'P2023%')\r\n" + 
			"  and LotDate > '2020-12-31' "+
			"    and ( GenevaPortfolio = ?1)\r\n" + 
			"    and (0 = ?2 or (select ProductID from cps_rds..product where SecID = t.SecID) = ?2)\r\n" + 
			"  order by TradeDate, 1, AcctNbr, ProductDimId ")
	List<StgGenTaxlots> findAllBaseGenTaxlots(String acctNbr, Long ProductId);

}
