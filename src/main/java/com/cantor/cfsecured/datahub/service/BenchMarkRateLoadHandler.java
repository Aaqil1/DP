package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.BenchMarkDetails;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@Qualifier("benchMarkRateLoadHandler")
public class BenchMarkRateLoadHandler implements RestApiResults {
	@SuppressWarnings("unchecked")
	@Override
	public List<Object> getRestApiResults(Integer templateId, Object apiResults, String businessDate,
			Integer dataEventId) {
		List<Object> resultSet = Collections.emptyList();

		ObjectMapper oMapper = new ObjectMapper();

		// object -> Map
		if (apiResults != null) {
			Map<Integer, Object> resultMap = oMapper.convertValue(apiResults, Map.class);
			log.info("got records from restAPI" + resultMap.size());

			Map<Integer, Object> ratesMap = (Map<Integer, Object>) resultMap.get("rates");
			Map<Integer, Object> definitionsMap = (Map<Integer, Object>) resultMap.get("definitions");

			List<BenchMarkDetails> benchmarkList = Collections.emptyList();
			String json = null;

			if (ratesMap.size() > 0 && definitionsMap.size() > 0) {
				benchmarkList = new ArrayList<BenchMarkDetails>();
				for (Map.Entry<Integer, Object> ratesObj : ratesMap.entrySet()) {
					Map<String, Object> ratesValueObj = (Map<String, Object>) ratesObj.getValue();
					BenchMarkDetails benchMarkDetails = null;
					for (Map.Entry<Integer, Object> defObj : definitionsMap.entrySet()) {
						{
							Map<String, Object> defsValueObj = (Map<String, Object>) defObj.getValue();

							if ((defsValueObj.get("id") == ratesValueObj.get("benchmarkDefinitionId"))) {
								benchMarkDetails = new BenchMarkDetails();
								benchMarkDetails
										.setBenchmarkDefinitionId(ratesValueObj.get("benchmarkDefinitionId") != null
												? (Integer) ratesValueObj.get("benchmarkDefinitionId")
												: null);
								benchMarkDetails.setShortName(
										defsValueObj.get("shortName") != null ? defsValueObj.get("shortName").toString()
												: null);
								benchMarkDetails.setLongName(
										defsValueObj.get("longName") != null ? defsValueObj.get("longName").toString()
												: null);
								benchMarkDetails.setDefActive(
										defsValueObj.get("active") != null ? defsValueObj.get("active").toString()
												: null);
								benchMarkDetails.setCurrency(
										defsValueObj.get("currency") != null ? defsValueObj.get("currency").toString()
												: null);
								benchMarkDetails.setBusinessDate(ratesValueObj.get("businessDate") != null
										? ratesValueObj.get("businessDate").toString()
										: null);
								benchMarkDetails.setValue(
										ratesValueObj.get("value") != null ? (double) ratesValueObj.get("value")
												: null);
								benchMarkDetails.setLoadTime(
										ratesValueObj.get("loadTime") != null ? ratesValueObj.get("loadTime").toString()
												: null);
							}
						}
					}
					benchmarkList.add(benchMarkDetails);
				}
			}

			if (benchmarkList.size() > 0) {
				resultSet = new ArrayList<Object>();
				for (int i = 0; i < benchmarkList.size(); i++) {

					JSONObject jsonObj = new JSONObject(benchmarkList.get(i));
					jsonObj.put(DataPublisherConstants.JSON_EVENT_ID,
							String.valueOf(dataEventId != null ? dataEventId : null));
					jsonObj.put(DataPublisherConstants.JSON_TEMPLATE_ID,
							String.valueOf(templateId != null ? templateId : null));

					resultSet.add(jsonObj.toString());
				}
			}
			log.info("resultSet size" + resultSet.size());
		}

		return resultSet;
	}

}
