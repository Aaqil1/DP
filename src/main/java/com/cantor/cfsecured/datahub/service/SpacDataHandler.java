package com.cantor.cfsecured.datahub.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.cantor.cfsecured.datahub.model.DataEvent;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.SpacShares;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SpacDataHandler implements RestApiResults {

	@Override
	public List<Object> getRestApiResults(Integer templateId, Object apiResults, String businessDate,
										  DataEvent dataEvent) {

		log.info(" Start to create tasks for Spac Data event {}", dataEvent.getEventId());

		List<Object> objArray = (List<Object>) apiResults;

		return objArray.stream().map(share -> getSpacData(share, dataEvent.getEventId(), templateId)).collect(Collectors.toList());

	}

	private String getSpacData(Object object, int dataEventId, int templateId) {
		SpacShares spac = new SpacShares();

		LinkedHashMap<String, Object> share = (LinkedHashMap<String, Object>) object;
		spac.setSpacId(String.valueOf(share.get("spac_id")));
		spac.setNewTicker(getStringValue(share.get("new_ticker")));
		spac.setIssuerName(getStringValue(share.get("issuer_name")));
		spac.setCantorCoverage(getStringValue(share.get("cantor_coverage")));
		spac.setUnitTicker(getStringValue(share.get("unit_ticker")));
		spac.setCommonTicker(getStringValue(share.get("common_ticker")));
		spac.setWarrantTicker(getStringValue(share.get("warrant_ticker")));
		spac.setRightsTicker(getStringValue(share.get("rights_ticker")));
		spac.setStatus(getStringValue(share.get("status")));
		spac.setIpoPricingDate(getDateStringValue(share.get("ipo_pricing_date")));
		spac.setAnticipatedVoteDate(getDateStringValue(share.get("anticipated_vote_date")));
		spac.setCommonIssueRatio(getDoubleValue(share.get("common_issue_ratio")));
		spac.setWarrantIssueRatio(getDoubleValue(share.get("warrant_issue_ratio")));
		spac.setRightsIssueRatio(getDoubleValue(share.get("rights_issue_ratio")));
		spac.setWarrantExpiryDate(getDateStringValue(share.get("warrant_expiry_date")));
		spac.setWarrantStrike(getDoubleValue(share.get("warrant_strike")));
		spac.setTargetGeography(getStringValue(share.get("target_geography")));
		spac.setTargetIndustry(getStringValue(share.get("target_industry")));
		spac.setTargetSubSector(getStringValue(share.get("target_sub_sector")));
		spac.setInitialSpacExpiration(getDateStringValue(share.get("initial_spac_expiration")));
		spac.setSpacExtended(getStringValue(share.get("spac_extended")));
		spac.setLastReportedCitDate(getDateStringValue(share.get("last_reported_cit_date")));
		spac.setLastReportedCitPerShare(getDoubleValue(share.get("last_reported_cit_per_share")));
		spac.setCitThroughToday(getDoubleValue(share.get("cit_through_today")));
		spac.setFpaPrice(getDoubleValue(share.get("fpa_price")));
		spac.setTickerPriceCommon(getDoubleValue(share.get("ticker_price_common")));
		spac.setTickerPriceRight(getDoubleValue(share.get("ticker_price_right")));
		spac.setTickerPriceUnit(getDoubleValue(share.get("ticker_price_unit")));
		spac.setTickerPriceWarrant(getDoubleValue(share.get("ticker_price_warrant")));
		spac.setUnderwriterRanking(getStringValue(share.get("underwriter_ranking")));
		spac.setSectorRanking(getStringValue(share.get("sector_ranking")));
		spac.setRemainingShareCount(getLongValue(share.get("remaining_share_count")));
		spac.setCurrentTerminalDate(getDateStringValue(share.get("current_terminal_date")));

		return getJsonData(spac, dataEventId, templateId);

	}
	
	private String getStringValue(Object param) {
		
		return param != null? String.valueOf(param) : StringUtils.EMPTY;
	}

	private String getDateStringValue(Object param) {
		
		return param != null? String.valueOf(param) : null;
	}

	
	private Double getDoubleValue(Object param) {
		
		return param != null? Double.valueOf(String.valueOf(param)) : null;
	}

	private Long getLongValue(Object param) {
		
		return param != null? Long.valueOf(String.valueOf(param)) : null;
	}

	private String getJsonData(SpacShares data, int dataEventId, int templateId) {

		JSONObject jsonObj = new JSONObject(data);
		jsonObj.put(DataPublisherConstants.JSON_EVENT_ID, String.valueOf(dataEventId));
		jsonObj.put(DataPublisherConstants.JSON_TEMPLATE_ID, String.valueOf(templateId));

		return jsonObj.toString();
	}

}
