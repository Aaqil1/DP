package com.cantor.cfsecured.datahub.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
			Integer dataEventId) {

		List<Object> objArray = (List<Object>) apiResults;

		return objArray.stream().map(share -> getSpacData(share, dataEventId, templateId)).collect(Collectors.toList());

	}

	private String getSpacData(Object object, int dataEventId, int templateId) {
		SpacShares spac = new SpacShares();

		LinkedHashMap<String, Object> share = (LinkedHashMap<String, Object>) object;
		spac.setSpacId(String.valueOf(share.get("spac_id")));
		spac.setNewTicker(String.valueOf(share.get("new_ticker")));
		spac.setIssuerName(String.valueOf(share.get("issuer_name")));
		spac.setCantorCoverage(String.valueOf(share.get("cantor_coverage")));
		spac.setUnitTicker(String.valueOf(share.get("unit_ticker")));
		spac.setCommonTicker(String.valueOf(share.get("common_ticker")));
		spac.setWarrantTicker(String.valueOf(share.get("warrant_ticker")));
		spac.setRightsTicker(String.valueOf(share.get("rights_ticker")));
		spac.setStatus(String.valueOf(share.get("status")));
		spac.setIpoPricingDate(String.valueOf(share.get("ipo_pricing_date")));
		spac.setAnticipatedVoteDate(String.valueOf(share.get("anticipated_vote_date")));
		spac.setCommonIssueRatio(share.get("common_issue_ratio") != null
				? Double.valueOf(String.valueOf(share.get("common_issue_ratio")))
				: null);
		spac.setWarrantIssueRatio(share.get("warrant_issue_ratio") != null
				? Double.valueOf(String.valueOf(share.get("warrant_issue_ratio")))
				: null);
		spac.setRightsIssueRatio(share.get("rights_issue_ratio") != null
				? Double.valueOf(String.valueOf(share.get("rights_issue_ratio")))
				: null);
		spac.setWarrantExpiryDate(String.valueOf(share.get("warrant_expiry_date")));
		spac.setWarrantStrike(
				share.get("warrant_strike") != null ? Double.valueOf(String.valueOf(share.get("warrant_strike")))
						: null);
		spac.setTargetGeography(String.valueOf(share.get("target_geography")));
		spac.setTargetIndustry(String.valueOf(share.get("target_industry")));
		spac.setTargetSubSector(String.valueOf(share.get("target_sub_sector")));
		spac.setInitialSpacExpiration(String.valueOf(share.get("initial_spac_expiration")));
		spac.setSpacExtended(String.valueOf(share.get("spac_extended")));
		spac.setLastReportedCitDate(String.valueOf(share.get("last_reported_cit_date")));
		spac.setLastReportedCitPerShare(share.get("last_reported_cit_per_share") != null
				? Double.valueOf(String.valueOf(share.get("last_reported_cit_per_share")))
				: null);
		spac.setCitThroughToday(
				share.get("cit_through_today") != null ? Double.valueOf(String.valueOf(share.get("cit_through_today")))
						: null);
		spac.setFpaPrice(
				share.get("fpa_price") != null ? Double.valueOf(String.valueOf(share.get("fpa_price"))) : null);
		spac.setTickerPriceCommon(share.get("ticker_price_common") != null
				? Double.valueOf(String.valueOf(share.get("ticker_price_common")))
				: null);
		spac.setTickerPriceRight(share.get("ticker_price_right") != null
				? Double.valueOf(String.valueOf(share.get("ticker_price_right")))
				: null);
		spac.setTickerPriceUnit(
				share.get("ticker_price_unit") != null ? Double.valueOf(String.valueOf(share.get("ticker_price_unit")))
						: null);
		spac.setTickerPriceWarrant(share.get("ticker_price_warrant") != null
				? Double.valueOf(String.valueOf(share.get("ticker_price_warrant")))
				: null);
		spac.setUnderwriterRanking(String.valueOf(share.get("underwriter_ranking")));
		spac.setSectorRanking(String.valueOf(share.get("sector_ranking")));
		spac.setRemainingShareCount(share.get("remaining_share_count") != null
				? Long.valueOf(String.valueOf(share.get("remaining_share_count")))
				: null);
		spac.setCurrentTerminalDate(String.valueOf(share.get("current_terminal_date")));

		return getJsonData(spac, dataEventId, templateId);

	}

	private String getJsonData(SpacShares data, int dataEventId, int templateId) {

		JSONObject jsonObj = new JSONObject(data);
		jsonObj.put(DataPublisherConstants.JSON_EVENT_ID, String.valueOf(dataEventId));
		jsonObj.put(DataPublisherConstants.JSON_TEMPLATE_ID, String.valueOf(templateId));

		return jsonObj.toString();
	}

}
