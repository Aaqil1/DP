package com.cantor.cfsecured.datahub.scheduler;

import java.io.File;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.FileProcessingService;
import com.cantor.cfsecured.datahub.service.IDataReader;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class FileReaderScheduler extends IDataReader {

	@Autowired
	private FileProcessingService fileProcessingService;
	
	
	
	@Async
	public void processFile(DataTemplate dataTemplate, File fileName) {
		log.info("Entering processFile method ");
		if(fileName != null) {
			log.info("Current file getting processed is -> {}" , fileName.getAbsolutePath());
			
			fileProcessingService.readFile(fileName, dataTemplate);
				
		} else {
			log.info("No files found to Process");
		}
		
		log.info("Exiting processFile method ");
	}
}
