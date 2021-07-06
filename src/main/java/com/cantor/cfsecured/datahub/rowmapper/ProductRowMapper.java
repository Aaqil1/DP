package com.cantor.cfsecured.datahub.rowmapper;

import java.math.BigInteger;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;

import org.springframework.jdbc.core.RowMapper;

import com.cantor.cfsecured.datahub.model.Product;

public class ProductRowMapper implements RowMapper<Product> {

	@Override
	public Product mapRow(ResultSet rs, int rowNum) throws SQLException {
		Product product = new Product();
		if(rs.getObject("PRSeq") != null) {
			product.setSourceUniqSeq(new BigInteger(rs.getString("PRSeq")));
		}
		product.setLongSecurityName(rs.getString("LongSecurityName"));
		if(rs.getString("ProductID") != null) {
			product.setProductID(new BigInteger(rs.getString("ProductID")));
		}
		
		product.setCusip(rs.getString("Cusip"));
		product.setCins(rs.getString("CINS"));
		product.setSedol(rs.getString("Sedol"));
		product.setIsin(rs.getString("ISIN"));
		
		product.setBloombergTicker(rs.getString("BloombergTicker"));
		product.setPreferredID(rs.getString("PreferredID"));
		product.setPreferredIDType(rs.getString("PreferredIDType"));
		product.setSrcSecurityType(rs.getString("SrcSecurityType"));
		product.setSecurityType(rs.getString("SecurityType"));
		product.setSecuritySubType(rs.getString("SecuritySubType"));
		
		product.setPrimaryExchangeCode(rs.getString("PrimaryExchangeCode"));
		product.setSecurityIssueCCY(rs.getString("SecurityIssueCCY"));
		product.setIssueCountry(rs.getString("IssueCountry"));
		product.setIssuerCountry(rs.getString("IssuerCountry"));
		
		product.setDtcEligible(rs.getString("DTCEligible"));
		if(rs.getDate("LastSrcModDate") != null) {
			product.setLastSrcModDate(new Date(rs.getDate("LastSrcModDate").getTime()));
		}
		
		product.setCommonCode(rs.getString("CommonCode"));
		if(rs.getObject("MasterSecId") != null) {
			product.setMasterSecId(new BigInteger(rs.getString("MasterSecId")));
		}
		if(rs.getObject("SecId") != null) {
			product.setSecId(new BigInteger(rs.getString("SecId")));
		}
		
		product.setBbGlobalID(rs.getString("BB_Global_ID"));
		product.setBbMarketSectorDes(rs.getString("BB_MARKET_SECTOR_DES"));
		
		product.setBbIndustrySector(rs.getString("BB_INDUSTRY_SECTOR"));
		product.setBbIndustryGroup(rs.getString("BB_INDUSTRY_GROUP"));
		product.setBbIndustrySubGroup(rs.getString("BB_INDUSTRY_SUBGROUP"));
		product.setBroadRidgeSecurityType(rs.getString("BROADRIDGE_SECURITY_TYPE"));
		product.setBbSecurityType(rs.getString("BB_SECURITY_TYP"));
		
		return product;
	}

}
