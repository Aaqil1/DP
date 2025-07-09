package com.cantor.cfsecured.datahub.config;


import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

@Configuration
public class ConsumerConfiguration {

	
	  
    @Bean
    public CacheManager cacheManager() {

        Caffeine<Object, Object> caffeineCacheBuilder =
                Caffeine.newBuilder()
                        .maximumSize(5000)
                        .expireAfterAccess(
                                5, TimeUnit.HOURS);

        CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager(DataPublisherConstants.CACHE_PRODUCTS);

        caffeineCacheManager.setCaffeine(caffeineCacheBuilder);
        return caffeineCacheManager;

    }
}
