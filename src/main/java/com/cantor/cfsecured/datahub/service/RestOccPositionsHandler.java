package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.cantor.cfsecured.datahub.model.DataEvent;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.OccPositionsSource;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Qualifier("restOccPositionsHandler")
public class RestOccPositionsHandler implements RestApiResults {

	@Override
	public List<Object> getRestApiResults(Integer templateId, Object apiResults, String businessDate,
										  DataEvent dataEvent) {
		log.info("Start to get all rows for Occ Positions eventId: {}", dataEvent.getEventId());
		List<OccPositionsSource> occPositionsSourceList = new ArrayList<OccPositionsSource>();
		List<Object> resultSet = Collections.emptyList();
		String apiResultsDetails = (String) apiResults;
		if (apiResults != null) {
			apiResultsDetails = apiResultsDetails.replaceAll("[ ]{2,}", "");
			apiResultsDetails = apiResultsDetails.replaceAll(",,", ",");
			String[] rawData = apiResultsDetails.split("\n");
			for (int i = 1; i < rawData.length; i++) {
				String[] columnData = rawData[i].split(",");
				OccPositionsSource occPositionsSource = new OccPositionsSource();
				occPositionsSource.setBusinessDate(businessDate);
				occPositionsSource.setSecuritySymbol(columnData[0].trim());
				occPositionsSource.setSecurityType(columnData[1].trim());
				occPositionsSource.setCurrentPosLimit(columnData[2].trim());
				occPositionsSource.setCurrentNearTermLimit(columnData[3].trim());

				occPositionsSourceList.add(occPositionsSource);
			}
		}
		if (occPositionsSourceList.size() > 0) {
			resultSet = new ArrayList<Object>();
			for (int i = 0; i < occPositionsSourceList.size(); i++) {
				JSONObject jsonObj = new JSONObject(occPositionsSourceList.get(i));
				jsonObj.put(DataPublisherConstants.JSON_EVENT_ID,
						String.valueOf(dataEvent.getEventId() != null ? dataEvent.getEventId() : null));
				jsonObj.put(DataPublisherConstants.JSON_TEMPLATE_ID,
						String.valueOf(templateId != null ? templateId : null));

				resultSet.add(jsonObj.toString());
			}
		}
		log.info("Extraction of all rows are completed for eventId :{}", dataEvent.getEventId());
		return resultSet;
	}
}
