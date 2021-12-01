package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.model.BvalPriceSource;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RestApiResultsImpl implements RestApiResults {

	public static final String BENCHMARKLOAD_TASK_TEMPLATE = "LoadBenchMarkDetails";
	public static final String BVALPRICE_TEMPLATENAME = "LoadBvalPriceDetails";

	@SuppressWarnings({ "unchecked", "unlikely-arg-type" })
	@Override
	public List<Object> getRestApiResults(String templateName, Object apiResults, String businessDate) {
		List<Object> resultSet = Collections.emptyList();
		ObjectMapper oMapper = new ObjectMapper();

		// object -> Map
		if (apiResults != null && templateName.equals(BENCHMARKLOAD_TASK_TEMPLATE)) {
			Map<Integer, Object> resultMap = oMapper.convertValue(apiResults, Map.class);
			log.info("got records from restAPI" + resultMap.size());

			Map<Integer, Object> ratesMap = (Map<Integer, Object>) resultMap.get("rates");

			if (ratesMap.size() > 0) {
				log.info("got records from restAPI" + ratesMap.size());
				resultSet = new ArrayList<Object>();
				for (Map.Entry<Integer, Object> obj : ratesMap.entrySet()) {
					resultSet.add(obj.getValue());
				}
			}

		}

		if (apiResults != null && templateName.equals(BVALPRICE_TEMPLATENAME)) {

			Map<String, Object> bvalMap = oMapper.convertValue(apiResults, Map.class);
			log.info("got records from restAPI" + bvalMap.size());

			List<BvalPriceSource> bvalPriceSourceList = new ArrayList<BvalPriceSource>();
			// String response = bvalMap.toString();
			JSONObject responseObject = new JSONObject(bvalMap);
			log.info("response in string " + responseObject.toString());
			JSONArray dataObjectArray = responseObject.getJSONArray("data");
			log.info("json data length " + dataObjectArray.length());

			int priceArrayCount = 0;
			priceArrayCount = dataObjectArray.length();
			log.info("price array count " + priceArrayCount);
			String json = null;

			if (priceArrayCount > 0) {

				for (int i = 0; i < dataObjectArray.length(); i++) {

					JSONArray pricesArray = dataObjectArray.getJSONObject(i).getJSONArray("prices");
					JSONObject instrumentObj = dataObjectArray.getJSONObject(i).getJSONObject("instrument");

//					log.info("price array size " + pricesArray.length());
//
//					log.info("instrument  size " + instrumentObj.length());

					for (int j = 0; j < pricesArray.length(); j++) {
						BvalPriceSource bvalPriceSource = new BvalPriceSource();
						if (instrumentObj.get("bb_global") != null) {
							bvalPriceSource.setMASTER_SEC_ID(instrumentObj.get("bb_global").toString());
						} else
							bvalPriceSource.setMASTER_SEC_ID("");

						if (!pricesArray.getJSONObject(j).isNull("int_ACC")
								&& !(pricesArray.getJSONObject(j).get("int_ACC").toString().equalsIgnoreCase(""))) {
							bvalPriceSource.setAccruedInterest(pricesArray.getJSONObject(j).getDouble("int_ACC"));
						} else {
							bvalPriceSource.setAccruedInterest(0.0);
						}

						if (!pricesArray.getJSONObject(j).isNull("yield")
								&& !(pricesArray.getJSONObject(j).get("yield").toString().equalsIgnoreCase(""))) {
							bvalPriceSource.setYield(pricesArray.getJSONObject(j).getDouble("yield"));
						} else
							bvalPriceSource.setYield(0.0);

						if (!(dataObjectArray.getJSONObject(i).isNull("details"))) {
							bvalPriceSource.setBusinessDate(dataObjectArray.getJSONObject(i).getJSONObject("details")
									.getString("businessDate"));
						} else

							bvalPriceSource.setBusinessDate(businessDate);
						if (pricesArray.getJSONObject(j).get("priceSource") != null && !(pricesArray.getJSONObject(j)
								.get("priceSource").toString().equalsIgnoreCase("null")))
							bvalPriceSource.setPriceSource(pricesArray.getJSONObject(j).getString("priceSource"));
						else
							bvalPriceSource.setPriceSource("");
						bvalPriceSource.setPriceDate(pricesArray.getJSONObject(j).getString("priceDate"));
						if ((instrumentObj.get("currency") != null)
								&& !(instrumentObj.get("currency").toString().equalsIgnoreCase("null"))) {
							bvalPriceSource.setCcy(instrumentObj.get("currency").toString());
							bvalPriceSource.setTradeCcy(instrumentObj.get("currency").toString());

						}

						else {
							bvalPriceSource.setCcy("");
							bvalPriceSource.setTradeCcy("");
						}

						bvalPriceSource.setExchCode(" ");
						if (!pricesArray.getJSONObject(j).isNull("bidPrice"))
							bvalPriceSource.setPriceBid(pricesArray.getJSONObject(j).getDouble("bidPrice"));
						else
							bvalPriceSource.setPriceBid(0);
						if (!pricesArray.getJSONObject(j).isNull("askPrice"))
							bvalPriceSource.setPriceAsk(pricesArray.getJSONObject(j).getDouble("askPrice"));
						else
							bvalPriceSource.setPriceAsk(0);
						bvalPriceSource.setPriceMid(
								Double.sum(bvalPriceSource.getPriceBid(), bvalPriceSource.getPriceAsk()) / 2);

						if (!pricesArray.getJSONObject(j).isNull("price"))
							bvalPriceSource.setPriceLast(pricesArray.getJSONObject(j).getDouble("price"));
						else
							bvalPriceSource.setPriceLast(0);

						if (!pricesArray.getJSONObject(j).isNull("cleanPrice"))
							bvalPriceSource.setPriceDirtyClean(pricesArray.getJSONObject(j).getBoolean("cleanPrice"));
						if (!pricesArray.getJSONObject(j).isNull("priceScore"))
							bvalPriceSource.setPriceScore(pricesArray.getJSONObject(j).get("priceScore"));
						else {
							bvalPriceSource.setPriceScore(0);
						}
						bvalPriceSource.setTradeCcy(instrumentObj.get("currency").toString());

						if ((!instrumentObj.isNull("cusip"))
								&& !(instrumentObj.get("cusip").toString().equalsIgnoreCase("null")))
							if (instrumentObj.has("cusip"))
								bvalPriceSource.setCUSIP(instrumentObj.get("cusip").toString());
							else
								bvalPriceSource.setCUSIP("");

						if ((!instrumentObj.isNull("isin"))
								&& !(instrumentObj.get("isin").toString().equalsIgnoreCase("null")))
							bvalPriceSource.setISIN(instrumentObj.get("isin").toString());
						else
							bvalPriceSource.setISIN("");

						if ((!instrumentObj.isNull("sedol"))
								&& !(instrumentObj.get("sedol").toString().equalsIgnoreCase("null")))
							bvalPriceSource.setSEDOL(String.valueOf(instrumentObj.get("sedol")));
						else
							bvalPriceSource.setSEDOL("");

						if ((instrumentObj.get("bloomberg_code") != null))
							bvalPriceSource.setBLOOMBERG_COMMON_CODE(instrumentObj.get("bloomberg_code").toString());
						else
							bvalPriceSource.setBLOOMBERG_COMMON_CODE("");

						bvalPriceSourceList.add(bvalPriceSource);

					}
					log.info("bvalPriceSourceList size" + bvalPriceSourceList.size());
				}
				if (bvalPriceSourceList.size() > 0) {
					resultSet = new ArrayList<Object>();
					for (int i = 0; i < bvalPriceSourceList.size(); i++) {
						//for (int i = 0; i < 2; i++) {	
						try {
							json = new ObjectMapper().writeValueAsString(bvalPriceSourceList.get(i));
							resultSet.add(json);
						} catch (JsonProcessingException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
					log.info("resultSet size" + resultSet.size());
				}

			}
		}
		return resultSet;
	}
}
