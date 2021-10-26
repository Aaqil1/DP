package com.cantor.cfsecured.datahub.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import com.cantor.cfsecured.datahub.benchmark.model.Benchmarkinfo;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.DataTemplateService;

@Component

public class RestTemplateController {

	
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

	public Object findRateUsingGET(String businessDate) throws RestClientException {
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
		
		String sourcepath = apiClient.getbashpath();
		String path = UriComponentsBuilder.fromPath(sourcepath+"/{businessDate}").
				buildAndExpand(uriVariables).toUriString();
		
		
	
		final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
		final HttpHeaders headerParams = new HttpHeaders();
		final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

		final String[] accepts = { "application/json;charset=UTF-8" };
		final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
		final String[] contentTypes = {};
		final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

		String[] authNames = new String[] {};

		ParameterizedTypeReference<Benchmarkinfo> returnType = new ParameterizedTypeReference<Benchmarkinfo>() {
		};
		return apiClient.invokeAPI(path, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept,
				contentType, authNames, returnType);
	}

}
