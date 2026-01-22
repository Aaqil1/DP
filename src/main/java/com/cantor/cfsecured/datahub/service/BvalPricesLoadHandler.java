package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.cantor.cfsecured.datahub.model.DataEvent;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.BvalPriceSource;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

import static org.apache.commons.lang3.StringUtils.EMPTY;;

@Slf4j
@Component
@Qualifier("bvalPricesLoadHandler")
public class BvalPricesLoadHandler implements RestApiResults {

	public static final String NULL = "null";

	public static final String ZERO = "0.0";

	@SuppressWarnings({ "unchecked", "unlikely-arg-type" })
	@Override
	public List<Object> getRestApiResults(Integer templateId, Object apiResults, String businessDate,
										  DataEvent dataEvent) {
		
		log.info(" Start to create tasks for Bval Prices event {}", dataEvent.getEventId());
		List<Object> resultSet = Collections.emptyList();
		ObjectMapper oMapper = new ObjectMapper();
		if (apiResults != null) {

			Map<String, Object> bvalMap = oMapper.convertValue(apiResults, Map.class);
			log.info("got records from restAPI {}" , bvalMap.size());
			List<BvalPriceSource> bvalPriceSourceList = new ArrayList<BvalPriceSource>();
			JSONObject responseObject = new JSONObject(bvalMap);
			JSONArray dataObjectArray = responseObject.getJSONArray("data");

			String json = null;

			if (dataObjectArray!= null && dataObjectArray.length() > 0) {

				for (int i = 0; i < dataObjectArray.length(); i++) {

					JSONArray pricesArray = dataObjectArray.getJSONObject(i).getJSONArray("prices");
					JSONObject instrumentObj = dataObjectArray.getJSONObject(i).getJSONObject("instrument");

					for (int j = 0; j < pricesArray.length(); j++) {
						BvalPriceSource bvalPriceSource = new BvalPriceSource();

						bvalPriceSource.setMASTER_SEC_ID(getStringValue(instrumentObj, "bb_global", EMPTY));

						bvalPriceSource.setAccruedInterest(
								Double.valueOf(getStringValue(pricesArray.getJSONObject(j), "int_ACC", ZERO)));

						bvalPriceSource.setYield(getDoubleValue(pricesArray.getJSONObject(j), "yield"));
						
						Double priceFactor = null;
						if(isExists(pricesArray.getJSONObject(j),"priceFactor")) {
							priceFactor = getDoubleValue(pricesArray.getJSONObject(j),"priceFactor");
							bvalPriceSource.setPriceFactor(priceFactor);
						}
						
	
						if (!(dataObjectArray.getJSONObject(i).isNull("details"))) {

							bvalPriceSource.setBusinessDate(
									getStringValue(dataObjectArray.getJSONObject(i).getJSONObject("details"),
											"businessDate", businessDate));
							bvalPriceSource.setProjectedAccruedInterest(
									getDoubleValue(dataObjectArray.getJSONObject(i).getJSONObject("details"),
											"accruedInterest"));
							
							if(priceFactor == null) {
								priceFactor =
										getDoubleValue(dataObjectArray.getJSONObject(i).getJSONObject("details"),
												"priceFactor");
							}
						

						} else {
							bvalPriceSource.setBusinessDate(businessDate);
						}
						
						bvalPriceSource.setPriceFactor(priceFactor);
						bvalPriceSource
								.setPriceSource(getStringValue(pricesArray.getJSONObject(j), "priceSource", EMPTY));

						bvalPriceSource.setPriceDate(pricesArray.getJSONObject(j).getString("priceDate"));

						bvalPriceSource.setCcy(getStringValue(instrumentObj, "currency", getStringValue(pricesArray.getJSONObject(j), "currency", EMPTY)));
						bvalPriceSource.setTradeCcy(getStringValue(instrumentObj, "currency", getStringValue(pricesArray.getJSONObject(j), "currency", EMPTY)));

						bvalPriceSource.setExchCode(EMPTY);

						bvalPriceSource.setPriceBid(getDoubleValue(pricesArray.getJSONObject(j), "bidPrice"));
						bvalPriceSource.setPriceAsk(getDoubleValue(pricesArray.getJSONObject(j), "askPrice"));
						bvalPriceSource.setPriceMid(
								Double.sum(bvalPriceSource.getPriceBid(), bvalPriceSource.getPriceAsk()) / 2);

						bvalPriceSource.setPriceLast(getDoubleValue(pricesArray.getJSONObject(j), "price"));

						bvalPriceSource.setPriceDirtyClean(getBooleanValue(pricesArray.getJSONObject(j), "cleanPrice"));
						bvalPriceSource.setPriceScore(getDoubleValue(pricesArray.getJSONObject(j), "priceScore"));

						bvalPriceSource.setCUSIP(getStringValue(instrumentObj, "cusip", EMPTY));
						bvalPriceSource.setISIN(getStringValue(instrumentObj, "isin", EMPTY));
						bvalPriceSource.setSEDOL(getStringValue(instrumentObj, "sedol", EMPTY));
						bvalPriceSource
								.setBLOOMBERG_COMMON_CODE(getStringValue(instrumentObj, "bloomberg_code", EMPTY));

						bvalPriceSourceList.add(bvalPriceSource);

					}
				}

			}
			if (bvalPriceSourceList.size() > 0) {
				resultSet = new ArrayList<Object>();
				for (int i = 0; i < bvalPriceSourceList.size(); i++) {
					JSONObject jsonObj = new JSONObject(bvalPriceSourceList.get(i));
					jsonObj.put(DataPublisherConstants.JSON_EVENT_ID,
							String.valueOf(dataEvent.getEventId() != null ? dataEvent.getEventId() : null));
					jsonObj.put(DataPublisherConstants.JSON_TEMPLATE_ID,
							String.valueOf(templateId != null ? templateId : null));

					resultSet.add(jsonObj.toString());
				}
			}

		}

		return resultSet;
	}

	private String getStringValue(JSONObject object, String key, String defValue) {

		try {
			if (object.has(key) && object.get(key) != null 
					&& !NULL.equalsIgnoreCase(object.get(key).toString())
					&& !EMPTY.equalsIgnoreCase(object.get(key).toString())) {

				return object.getString(key);
			}
		} catch (Exception e) {
			log.error(" Error in processing value for the key {} for the object {} ", key, object);
		}

		return defValue;
	}

	private Double getDoubleValue(JSONObject object, String key) {

		try {
			if (object.has(key) && object.get(key) != null) {

				return object.getDouble(key);
			}
		} catch (Exception e) {
			log.error(" Error in processing value for the key {} for the object {} ", key, object);
			log.error("Exception occured : ,", e);
		}

		return Constants.ZERO;
	}
	

	private boolean isExists(JSONObject object, String key) {
		boolean isExists = Boolean.FALSE;

		try {
			if (object.has(key) && object.get(key) != null) {

				isExists =  Boolean.TRUE;
			}
		} catch (Exception e) {
			log.error(" Error in processing value for the key {} for the object {} ", key, object);
			log.error("Exception occured : ,", e);
		}

		return isExists;
	}

	private Boolean getBooleanValue(JSONObject object, String key) {

		try {
			if (object.has(key) && object.get(key) != null && !object.get(key).toString().equalsIgnoreCase(EMPTY)) {

				return object.getBoolean(key);
			}
		} catch (Exception e) {
			log.error(" Error in processing value for the key {} for the object {} ", key, object);
		}

		return Boolean.FALSE;
	}
}
