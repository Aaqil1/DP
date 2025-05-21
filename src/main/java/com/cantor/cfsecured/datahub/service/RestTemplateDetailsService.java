package com.cantor.cfsecured.datahub.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.controller.ApiClient;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RestTemplateDetailsService {

	private ApiClient apiClient;
	
	public static String INFINITE_DATE = "9999-12-31";

	public RestTemplateDetailsService() {
		this(new ApiClient());
	}

	@Autowired
	public RestTemplateDetailsService(ApiClient apiClient) {
		this.apiClient = apiClient;
	}

	public ApiClient getApiClient() {
		return apiClient;
	}

	public void setApiClient(ApiClient apiClient) {
		this.apiClient = apiClient;
	}

	public Object resttemplateDetails(String path, String serviceConfig, HttpMethod httpMethod, Map<String,String> queryParamsMap,
									  HttpHeaders headerParams)
			throws RestClientException {
		Object postBody = null;

		final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
		final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

		final String[] accepts = { "application/json;charset=UTF-8" };
		final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
		final String[] contentTypes = {};
		final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

		String[] authNames = new String[] {};

		if (queryParamsMap != null) {
			ParameterizedTypeReference<String> returnType = new ParameterizedTypeReference<String>() {};
			for (Map.Entry<String, String> entry : queryParamsMap.entrySet()) {
				List<String> queryParamValue = new ArrayList<String>();
				queryParamValue.add(entry.getValue());
				String queryParamKey = entry.getKey();
				queryParams.put(queryParamKey, queryParamValue);
			}
			return apiClient.invokeAPI(path, serviceConfig, httpMethod, queryParams, postBody, headerParams, formParams,
					accept, contentType, authNames, returnType);
		} else {
			ParameterizedTypeReference<Object> returnType = new ParameterizedTypeReference<Object>() {};
			if (headerParams != null && !headerParams.isEmpty()
					&& isFxRatesAPI(headerParams)) {
				ParameterizedTypeReference<Resource> fxRatesReturnType = new ParameterizedTypeReference<Resource>() {};
				return apiClient.invokeAPI(path, serviceConfig, httpMethod, queryParams, postBody, headerParams, formParams,
						accept, contentType, authNames, fxRatesReturnType);
			}
			return apiClient.invokeAPI(path, serviceConfig, httpMethod, queryParams, postBody, headerParams, formParams,
					accept, contentType, authNames, returnType);
		}
	}

	private Boolean isFxRatesAPI(HttpHeaders headerParams) {
		Boolean isFxRatesAPI = false;
		if (headerParams.get(HttpHeaders.ACCEPT_ENCODING) != null && Objects.requireNonNull(headerParams.get(HttpHeaders.ACCEPT_ENCODING)).stream()
				.anyMatch(Constants.GZIP_ACCEPT_ENCODING::equals)) {
			isFxRatesAPI = true;
		}
		return isFxRatesAPI;
	}


	@SuppressWarnings("unchecked")
	public Object findDetails(String params, String sourcePathfromDB, String businessDate, HttpHeaders httpHeaders) {

		Map<String, String> sourcepathInfo = getURlformation(sourcePathfromDB);

		String extractedparam = "";
		Map<String, String> map = null;
		HttpMethod httpMethod = HttpMethod.GET;
		
		Map<String,String> queryParamsMap = null;

		if ((params == null || params.trim().length() == 0) ) {
			// no params specified
			// replace only business date if its a valid date
			if(!INFINITE_DATE.equals(businessDate)) {
				extractedparam = businessDate;	
			}
			
		} else {
			
			if(httpHeaders == null || httpHeaders.isEmpty()) {
				try {
					
					map = new ObjectMapper().readValue(params, LinkedHashMap.class);
					if (map.get("queryParams")!=null && "true".equals(map.get("queryParams"))) {
						map.remove("queryParams");
						queryParamsMap = mapQueryParameters(map, businessDate);
					} else {
						extractedparam = dbParamExtraction(map, businessDate);
					}
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
		if (map != null && map.get("HttpMethod") != null) {
			String methodIdentifier = map.get("HttpMethod");
			if (methodIdentifier.equals("POST")) {
				httpMethod = HttpMethod.POST;
			}

		}

		if (sourcepathInfo.size() <= 0 && extractedparam != null) {
			throw new HttpClientErrorException(HttpStatus.BAD_REQUEST,
					"Missing the required parameter 'businessDate' when calling findRateUsingGET");
		}

        assert extractedparam != null;
        assert httpHeaders != null;
        String path = (httpHeaders.containsKey(Constants.SOURCE_SYSTEM_PARAM) || (queryParamsMap != null && !Objects.requireNonNull(queryParamsMap).isEmpty())) ? sourcepathInfo.get("sourcePath")
				: sourcepathInfo.get("sourcePath") + "/" + extractedparam;
		String serviceConfig = sourcepathInfo.get("serviceConfig");

		return resttemplateDetails(path, serviceConfig, httpMethod, queryParamsMap, httpHeaders);
	}

	public Map<String, String> mapQueryParameters(Map<String, String> map, String businessDate) {
		for (Map.Entry<String, String> entry : map.entrySet()) {
			switch (entry.getValue()) {
				case "businessDate":
					map.put(entry.getKey(), businessDate.replaceAll("-", ""));
					break;
				default:
			}
		}
		return map;
	}
	
	@SuppressWarnings("unchecked")
	public Object submitData(String params, String sourcePathfromDB, Map<String, Object> uriVariables , String token) {

		Map<String, String> sourcepathInfo = getURlformation(sourcePathfromDB);

		String extractedparam = "";
		Map<String, String> map = null;
		

		if ((params != null && params.trim().length() > 0) ) {
			if(token == null) {
				try {
						map = new ObjectMapper().readValue(params, LinkedHashMap.class);
					if(map.containsKey(Constants.PATH_VARIABLES) 
							&& StringUtils.isNotEmpty(map.get(Constants.PATH_VARIABLES))) {
						extractedparam = dbParamExtraction(uriVariables);
					}
					
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
	
		if (sourcepathInfo.size() <= 0 && extractedparam != null) {
			throw new HttpClientErrorException(HttpStatus.BAD_REQUEST,
					"Missing the required info for url");
		}

		String path = sourcepathInfo.get("sourcePath") + extractedparam;
		String serviceConfig = sourcepathInfo.get("serviceConfig");

		Map<String,String> queryParamsMap = null;
		return resttemplateDetails(path, serviceConfig, HttpMethod.POST, queryParamsMap, new HttpHeaders());
	}
	
	private String dbParamExtraction(Map<String, Object> map) {
		log.info("replacing params - ",  map);
		StringBuilder finalurl = new StringBuilder();
		map.forEach((key,value)-> {
			finalurl.append( "/").append(value); 
		});

	
		log.info("extracted param url" + finalurl);
		return finalurl.toString();
	}

	private String dbParamExtraction(Map<String, String> map, String businessDate) {
		log.info("replacing params - business date {} and {}", businessDate, map);

		Iterator<Map.Entry<String, String>> itr = map.entrySet().iterator();
		List<String> valueList = new LinkedList<>();
		
		while (itr.hasNext()) {
			Map.Entry<String, String> entry = itr.next();
			valueList.add(entry.getValue());
		}
		String finalurl = new String();
		for (int i = 0; i < valueList.size() - 1; i++) {
			finalurl = finalurl + "/" + (String) valueList.get(i);
		}
		log.info("extracted param url" + finalurl);
		return finalurl;
	}

	private Map<String, String> getURlformation(String sourcePathfromDB) {
		String serviceConfig = null;
		String sourcePath = null;
		Map<String, String> sourcepathInfo = null;
		if (sourcePathfromDB != null) {

			// method to split the url configured from DB
			Pattern pattern = Pattern.compile("(https?://)([^:^/]*)(:\\d*)?(.*)?");
			Matcher matcher = pattern.matcher(sourcePathfromDB);

			matcher.find();

			String protocol = matcher.group(1);
			String domain = matcher.group(2);
			String port = matcher.group(3);

			sourcePath = matcher.group(4);
			serviceConfig = protocol + domain ;
			if (port != null) {
				serviceConfig = serviceConfig + port;
			}

			sourcepathInfo = new LinkedHashMap<>();
			sourcepathInfo.put("serviceConfig", serviceConfig);
			sourcepathInfo.put("sourcePath", sourcePath);
		} else {
			log.info("No configured service is available for the rest");
		}

		return sourcepathInfo;
	}

}
