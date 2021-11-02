package com.cantor.cfsecured.datahub.controller;

import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import com.cantor.cfsecured.datahub.pbtrade.controller.TaxlotController;
import com.cantor.cfsecured.datahub.service.DataEventService;

import lombok.extern.slf4j.Slf4j;

@Component
@RequestMapping(value = "/restTemplate")
@RestController
@Slf4j
public class RestTemplateController {

	@Autowired
	private DataEventService dataEventService;
	
	private ApiClient apiClient;

	public RestTemplateController() {
		this(new ApiClient());
	}

	@Autowired
	public RestTemplateController(ApiClient apiClient) {
		this.apiClient = apiClient;
	}

	public ApiClient getApiClient() {
		return apiClient;
	}

	public void setApiClient(ApiClient apiClient) {
		this.apiClient = apiClient;
	}

	public Object findDetailsUsingGET(String businessDate, String serviceConfig, String sourcePath) throws RestClientException {
		Object postBody = null;

		// verify the required parameter 'priceDate' is set
		if (businessDate == null) {
			throw new HttpClientErrorException(HttpStatus.BAD_REQUEST,
					"Missing the required parameter 'businessDate' when calling findRateUsingGET");
		}

		// create path and map variables
		final Map<String, Object> uriVariables = new HashMap<String, Object>();
		uriVariables.put("businessDate", businessDate);
//		String path = UriComponentsBuilder.fromPath("/api/market-data/benchmarks/{businessDate}")
//				.buildAndExpand(uriVariables).toUriString();
		
		String path = UriComponentsBuilder.fromPath(sourcePath+"/{businessDate}").
				buildAndExpand(uriVariables).toUriString();
		log.info("url caught sourcePath"+sourcePath);
		log.info("url caught"+path);
	
		final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
		final HttpHeaders headerParams = new HttpHeaders();
		final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

		final String[] accepts = { "application/json;charset=UTF-8" };
		final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
		final String[] contentTypes = {};
		final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

		String[] authNames = new String[] {};

		ParameterizedTypeReference<Object> returnType = new ParameterizedTypeReference<Object>() {
		};
		return apiClient.invokeAPI(path,serviceConfig, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept,
				contentType, authNames, returnType);
	}
	
	@RequestMapping(value = "/trigger/benchmarkrate-load", method = RequestMethod.GET)
	public String benchMarkRateProcessing(@RequestParam("BusinessDate") Date businessDate) {
		log.info("taxlots - benchmarkrate-load for {}", businessDate);
		this.dataEventService.createDataEvent("LoadBenchMarkDetails", businessDate.toLocalDate(), "EOD", null);
		return "SUCCESS";
	}


}
