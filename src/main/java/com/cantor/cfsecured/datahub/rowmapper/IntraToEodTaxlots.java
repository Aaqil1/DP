package com.cantor.cfsecured.datahub.rowmapper;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlots;
import com.cantor.cfsecured.datahub.pbtrade.model.IntraTaxlots;

public class IntraToEodTaxlots {

public static EodTaxlots getMapping(IntraTaxlots intraTaxlots,Date businessdate) {
		
	    EodTaxlots eodTaxlot = new EodTaxlots();
	    //Iterator<EodTaxlots> eodTaxlots =new Iterator<>();
		
		eodTaxlot.setTaxLotID(intraTaxlots.getTaxLotID());
		eodTaxlot.setAcctNbr(intraTaxlots.getAcctNbr());
		eodTaxlot.setAcctDimId(intraTaxlots.getAcctDimId());
		eodTaxlot.setProductDimId(intraTaxlots.getProductDimId());
		eodTaxlot.setLocalCost(intraTaxlots.getLocalCost());
		eodTaxlot.setLocalUnitCost(intraTaxlots.getLocalUnitCost());
		eodTaxlot.setLocalPrice(intraTaxlots.getLocalPrice());
		eodTaxlot.setQuantity(intraTaxlots.getQuantity());
		eodTaxlot.setCurrency(intraTaxlots.getCurrency());
		eodTaxlot.setTradeDate(intraTaxlots.getTradeDate());
		eodTaxlot.setSettleDate(intraTaxlots.getSettleDate());
		eodTaxlot.setEntryDate((java.sql.Date) businessdate);
		eodTaxlot.setLocalAccrued(intraTaxlots.getLocalAccrued());
		eodTaxlot.setLocalAccruedInterest(intraTaxlots.getLocalAccruedInterest());
		eodTaxlot.setLocalDividend(intraTaxlots.getLocalDividend());
		eodTaxlot.setUnrealizedFXGainLoss(intraTaxlots.getUnrealizedFXGainLoss());
		eodTaxlot.setUnrealizedPriceGain(intraTaxlots.getUnrealizedPriceGain());
		eodTaxlot.setOpenCloseInd(intraTaxlots.getOpenCloseInd());
		eodTaxlot.setCreateDate(new java.sql.Date(System.currentTimeMillis()));
		eodTaxlot.setLastModDate(intraTaxlots.getLastModDate());
		eodTaxlot.setLongShortInd(intraTaxlots.getLongShortInd());
		eodTaxlot.setSource(intraTaxlots.getSource());
		return eodTaxlot;
	}

public static List<EodTaxlots> getMappinglist(Iterable<IntraTaxlots> taxlot, java.sql.Date businessdate) {
	List<EodTaxlots> eodTaxlotlist=new ArrayList<>();
	 for (IntraTaxlots intraTaxlots : taxlot) {
	   EodTaxlots eodTaxlot = new EodTaxlots();
	    
		eodTaxlot.setTaxLotID(intraTaxlots.getTaxLotID());
		eodTaxlot.setAcctNbr(intraTaxlots.getAcctNbr());
		eodTaxlot.setAcctDimId(intraTaxlots.getAcctDimId());
		eodTaxlot.setProductDimId(intraTaxlots.getProductDimId());
		eodTaxlot.setLocalCost(intraTaxlots.getLocalCost());
		eodTaxlot.setLocalUnitCost(intraTaxlots.getLocalUnitCost());
		eodTaxlot.setLocalPrice(intraTaxlots.getLocalPrice());
		eodTaxlot.setQuantity(intraTaxlots.getQuantity());
		eodTaxlot.setCurrency(intraTaxlots.getCurrency());
		eodTaxlot.setTradeDate(intraTaxlots.getTradeDate());
		eodTaxlot.setSettleDate(intraTaxlots.getSettleDate());
		eodTaxlot.setEntryDate((java.sql.Date) businessdate);
		eodTaxlot.setLocalAccrued(intraTaxlots.getLocalAccrued());
		eodTaxlot.setLocalAccruedInterest(intraTaxlots.getLocalAccruedInterest());
		eodTaxlot.setLocalDividend(intraTaxlots.getLocalDividend());
		eodTaxlot.setUnrealizedFXGainLoss(intraTaxlots.getUnrealizedFXGainLoss());
		eodTaxlot.setUnrealizedPriceGain(intraTaxlots.getUnrealizedPriceGain());
		eodTaxlot.setOpenCloseInd(intraTaxlots.getOpenCloseInd());
		//eodTaxlot.setCreateDate(new java.sql.Date(System.currentTimeMillis()));
		eodTaxlot.setLastModDate(intraTaxlots.getLastModDate());
		eodTaxlot.setLongShortInd(intraTaxlots.getLongShortInd());
		eodTaxlot.setSource(intraTaxlots.getSource());
		eodTaxlotlist.add(eodTaxlot);
	 }
		return eodTaxlotlist;
}
}
