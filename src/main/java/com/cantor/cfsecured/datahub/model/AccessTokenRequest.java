package com.cantor.cfsecured.datahub.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccessTokenRequest{
	
    private boolean tokenRequired;
   
    private String signInUrl;
 
    private String password;
    
    private String userName;
}