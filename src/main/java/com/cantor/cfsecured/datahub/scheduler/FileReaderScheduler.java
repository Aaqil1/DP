package com.cantor.cfsecured.datahub.scheduler;

import java.io.File;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.AsyncExecutionConfig;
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
	
	@Autowired
	private AsyncExecutionConfig asyncExecutionConfig;
	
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
		
		if (asyncExecutionConfig.getAsyncExecutor() instanceof ThreadPoolTaskExecutor) {
			ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) asyncExecutionConfig.getAsyncExecutor();
			log.info(" FR Executor active count -----> {} ", executor.getActiveCount() + ":" + executor.getPoolSize());
		}
	}
}
