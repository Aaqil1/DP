package com.cantor.cfsecured.datahub.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import org.springframework.http.HttpMethod;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccessTokenRequest{
	
    private Boolean tokenRequired;
   
    private String signInUrl;
 
    private String password;
    
    private String userName;

    private HttpMethod httpMethod;
}