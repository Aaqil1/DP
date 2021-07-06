package com.cantor.cfsecured.datahub.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.model.DataTemplate;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class FixXmlReader extends IDataReader {

	@Autowired
	private FixXmlProcessingService fixXmlProcessingService;
	

	
	@Async
	public void processFile(DataTemplate dataTemplate, File fileName) {
		log.info("Entering processFile method of FixXmlReader");
		
		fixXmlProcessingService.readFile(fileName, dataTemplate); 
		
		log.info("Exiting processFile method of FixXmlReader ");
	}
	
}
