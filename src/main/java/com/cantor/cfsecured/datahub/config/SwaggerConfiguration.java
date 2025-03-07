/**package com.cantor.cfsecured.datahub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger.web.UiConfiguration;
import springfox.documentation.swagger.web.UiConfigurationBuilder;
import springfox.documentation.swagger2.annotations.EnableSwagger2;


@EnableWebMvc
@EnableSwagger2
@Configuration
public class SwaggerConfiguration {


	@Bean
	public Docket api() {
		return new Docket(DocumentationType.SWAGGER_2).select()

				.apis(RequestHandlerSelectors.basePackage("com.cantor.cfsecured.datahub.pbtrade.controller")
						.or(RequestHandlerSelectors.basePackage("com.cantor.cfsecured.datahub.controller")))

				.paths(PathSelectors.any()).build();//.apiInfo(apiInfo());
	}



	
	//to avoid models being exposed.
	@Bean  
	public UiConfiguration uiConfiguration() {
	    return UiConfigurationBuilder
	            .builder()
	            .defaultModelsExpandDepth(-1)
	            .build();
	}
}**/