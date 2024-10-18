package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.FxRatesSource;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Slf4j
@Component
@Qualifier("restFxRatesHandler")
public class RestFxRatesHandler implements RestApiResults {

	@Override
	public List<Object> getRestApiResults(Integer templateId, Object apiResults, String businessDate,
										  DataEvent dataEvent) {
		String exchangeCode = null;
		log.info("Start to get all rows for FxRates eventId: {}", dataEvent.getEventId());
		List<FxRatesSource> fxRatesSourceList = new ArrayList<FxRatesSource>();
		List<Object> resultSet = Collections.emptyList();
		String apiResultsDetails = (String) apiResults;
		try {
			if(dataEvent.getParams() !=null ) {
				Map<String, String> map = new ObjectMapper().readValue(dataEvent.getParams(), LinkedHashMap.class);
				exchangeCode = map.get("exchangeCode");
			}
			if (apiResults != null) {
				String[] rawData = apiResultsDetails.split("\n");
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.registerModules(new JavaTimeModule());
				for (int i = 1; i < rawData.length; i++) {
					String jsonData = rawData[i];
					FxRatesSource fxRatesSource = new FxRatesSource();

					JsonNode rootNode = objectMapper.readTree(jsonData);
					JsonNode updateDt = rootNode.path(Constants.FX_UPDATE_DT);
					fxRatesSource.setUpdateDt(updateDt.asText());

					JsonNode fxRate = rootNode.path(Constants.FX_RATE);
					JsonNode tradeZoneType = fxRate.path(Constants.FX_TRADE_ZONE_TYPE);
					if(tradeZoneType != null) {
						String tradeZoneTypeText = tradeZoneType.asText();
						if(!tradeZoneTypeText.isEmpty() && exchangeCode != null && !exchangeCode.equals(tradeZoneTypeText)){
							continue;
						}
						fxRatesSource.setTradeZoneType(tradeZoneTypeText);
					}
					JsonNode isActive = fxRate.path(Constants.FX_ISACTIVE);
					fxRatesSource.setIsActive(isActive.asBoolean());

					JsonNode vendorTicker = fxRate.path(Constants.FX_VENDOR_TICKER);
					if (vendorTicker != null) {
						fxRatesSource.setVendorTicker(vendorTicker.asText());
					}

					JsonNode baseCcy = fxRate.path(Constants.FX_BASE_CCY);
					if(baseCcy != null) {
						fxRatesSource.setBaseCcy(baseCcy.asText());
					}
					JsonNode quoteCcy = fxRate.path(Constants.FX_QUOTE_CCY);
					if(quoteCcy != null) {
						fxRatesSource.setQuoteCcy(quoteCcy.asText());
					}
					JsonNode vendor = fxRate.path(Constants.FX_VENDOR);
					if(vendor != null) {
						fxRatesSource.setVendor(vendor.asText());
					}
					JsonNode periodType = fxRate.path(Constants.FX_PERIOD_TYPE);
					if(periodType != null) {
						fxRatesSource.setPeriodType(periodType.asText());
					}
					JsonNode rate = fxRate.path(Constants.RATE);
					if(rate != null) {
						fxRatesSource.setRate(rate.decimalValue());
					}
					JsonNode rateDate = fxRate.path(Constants.FX_RATE_DATE);
					if(rateDate != null) {
						fxRatesSource.setRateDate(rateDate.asText());
					}
					JsonNode isInverseQuoted = fxRate.path(Constants.FX_IS_INVERSE_QUOTED);
					if(isInverseQuoted != null) {
						fxRatesSource.setIsInverseQuoted(isInverseQuoted.asBoolean());
					}
					log.info("fxRate {}", fxRatesSource);
					fxRatesSourceList.add(fxRatesSource);
				}
			}
			if (!fxRatesSourceList.isEmpty()) {
				resultSet = new ArrayList<>();
				for (int i = 0; i < fxRatesSourceList.size(); i++) {
					JSONObject jsonObj = new JSONObject(fxRatesSourceList.get(i));
					jsonObj.put(DataPublisherConstants.JSON_EVENT_ID,
							String.valueOf(dataEvent.getEventId() != null ? dataEvent.getEventId() : null));
					jsonObj.put(DataPublisherConstants.JSON_TEMPLATE_ID,
							String.valueOf(templateId != null ? templateId : null));

					resultSet.add(jsonObj.toString());
				}
			}
		} catch (IOException e) {
			log.error("Exception while processing FxRates data{} for dataEventId {}", e, dataEvent.getEventId());
		}
		log.info("Extraction of all rows are completed for eventId :{}", dataEvent.getEventId());
		return resultSet;
	}
}
