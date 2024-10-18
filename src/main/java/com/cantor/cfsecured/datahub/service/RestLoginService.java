package com.cantor.cfsecured.datahub.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.cantor.cfsecured.datahub.model.AccessTokenRequest;
import com.cantor.cfsecured.datahub.model.AccesstokenWrapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RestLoginService {

	
	 public String login(AccessTokenRequest request){
	        String bearerToken = null;

	        RestTemplate restTemplate = new RestTemplate();

	        MultiValueMap<String, String> headers = new LinkedMultiValueMap<String, String>();
	        Map<String, String> map = new HashMap<String, String>();
	        map.put("Content-Type", "application/json");
	        headers.setAll(map);

	        Map<String, java.io.Serializable> req_payload = new HashMap<String, java.io.Serializable>();
	        req_payload.put("password", request.getPassword());
	        req_payload.put("username", request.getUserName());
	        req_payload.put("disclaimer", true);

	        HttpEntity<?> requestEntity = new HttpEntity<>(req_payload, headers);

	        ResponseEntity<String> responseEntity = null;
	        try{
	            responseEntity = restTemplate.exchange(
	                   request.getSignInUrl(),
	                    request.getHttpMethod(),
	                    requestEntity,
	                    String.class);
	        }catch(RestClientException e){
	            log.error(e.getMessage());
	        }

	        HttpStatus statusCode = null;
	        if (responseEntity != null) {
	            statusCode = responseEntity.getStatusCode();
	        }
	        if (statusCode == HttpStatus.CREATED || statusCode == HttpStatus.ACCEPTED) {
	            ObjectMapper objectMapper = new ObjectMapper();
	            try{
	                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	                AccesstokenWrapper accesstokenWrapper = objectMapper.readValue(responseEntity.getBody(), AccesstokenWrapper.class);
	                bearerToken = accesstokenWrapper.getAccessToken();
	               
	            }catch(Exception e){
	                log.error(e.getMessage());
	            }
	        }

	        return bearerToken;
	    }
}
