package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@Qualifier("benchMarkRateLoadHandler")
public class BenchMarkRateLoadHandler implements RestApiResults {
	@SuppressWarnings("unchecked")
	@Override
	public List<Object> getRestApiResults(String templateName, Object apiResults, String businessDate) {
		List<Object> resultSet = Collections.emptyList();
		ObjectMapper oMapper = new ObjectMapper();

		// object -> Map
		if (apiResults != null) {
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
		return resultSet;
	}

}
