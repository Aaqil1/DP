package com.cantor.cfsecured.datahub.watcher;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.scheduler.FileReaderScheduler;
import com.cantor.cfsecured.datahub.service.DataTemplateService;
import com.cantor.cfsecured.datahub.service.FileProcessingService;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class FileWatcher {

	@Autowired
	private DataTemplateService dataTemplateService;
	
	@Autowired
	private FileReaderScheduler fileReaderScheduler;
	
	@Autowired
	private FileProcessingService fileProcessingService;
	
	@Async
	public void execute(String sourcePath) {
		
		Iterable<DataTemplate> dataTemplates = dataTemplateService.getTemplatesBySourcePath(sourcePath); 
		
		WatchService watchService = null;
		try {
			watchService  = FileSystems.getDefault().newWatchService();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Path path = null;
		Path dbSrcPath = null;
		try {
			
			/*File file = new File(new URI("file://"+sourcePath));
			
			path = Paths.get(file.toURI());
			
			*/
			
			dbSrcPath = Paths.get(sourcePath);
			
			log.info("dbSrcPath {}",dbSrcPath.toString());
			path = Paths.get(dbSrcPath.toUri());
			
			log.info("dbSrcPath {}",dbSrcPath.toString());
			
		} catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		WatchKey watchKey = null;
		try {
			path.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		try {
		while((watchKey = watchService.take()) != null) {
			/*try {
				//watchKey = watchService.take();
				
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}*/
			
			try {
				Thread.sleep(10000);
			} catch (InterruptedException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			List<WatchEvent<?>> events = watchKey.pollEvents();
			log.info("size of events {}" , events.size());
			
			for(WatchEvent<?> event : events) {
				String fileName = String.valueOf(event.context());
				
				log.info("file Name {}" , fileName);
				@SuppressWarnings("unchecked")
				Path name = ((WatchEvent<Path>)event).context();
				Path filePath = path.resolve(name);
				log.info("Absolute file path Name {}" , filePath.toString());
				log.info("Kind {}" , event.kind());
				
				DataTemplate dataTemplate = prepareFileProcessingData(dataTemplates, fileName);
				
				if(dataTemplate != null) {
					log.info("file Name in INNER for loop {}", fileName);
					boolean isFileAlreadyProcessed = fileProcessingService.isFileAlreadyProcessed(dataTemplate.getTemplateId(), fileName);
					if(!isFileAlreadyProcessed) {
						fileReaderScheduler.processFile(dataTemplate, filePath.toFile());
					} else {
						log.info("File Already processed {}",fileName);
					}
				} else {
					log.info("No Template found in DataBase for given file -> {}",fileName);
				}
			}
		
		watchKey.reset();
		
		}
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	private DataTemplate prepareFileProcessingData(Iterable<DataTemplate> dataTemplates, String fileName) {
		
		log.info("Entering method prepareFileProcessingData ");
		DataTemplate dataTemplate = null;
		Iterator<DataTemplate> itr = dataTemplates.iterator();
		int counter = 0;
		while(itr.hasNext()) {
			dataTemplate = itr.next();
			if(((fileName.startsWith(dataTemplate.getSourceName())) || (fileName.matches(dataTemplate.getSourceName()))) && dataTemplate.getSourceType().equalsIgnoreCase(fileName.substring(fileName.lastIndexOf('.')+1))) {
				counter++;
				log.info("Exiting method prepareFileProcessingData with number of records Found -> {}", counter);
				break;
				//return dataTemplate;
			} else {
				dataTemplate = null;
			}
		}
		log.info("Exiting method prepareFileProcessingData with number of records Found -> {}", counter);
		return dataTemplate;
	}
	
}
