package com.cantor.cfsecured.datahub.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccesstokenWrapper{
	
    private String accessToken;
    
    @JsonProperty("is_active")
    private boolean isActive;
    
    @JsonProperty("is_subscribed")
    private boolean isSubscribed;
}