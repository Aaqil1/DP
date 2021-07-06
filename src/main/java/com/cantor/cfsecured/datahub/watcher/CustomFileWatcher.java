package com.cantor.cfsecured.datahub.watcher;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Iterator;
import java.util.stream.Stream;

import org.apache.commons.io.comparator.LastModifiedFileComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.scheduler.FileReaderScheduler;
import com.cantor.cfsecured.datahub.service.DataReaderRuleFactory;
import com.cantor.cfsecured.datahub.service.DataTemplateService;
import com.cantor.cfsecured.datahub.service.FileProcessingService;
import com.cantor.cfsecured.datahub.service.IDataReader;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class CustomFileWatcher {

	private static final String FILE_ARCHIVE_FOLDER_NAME = "ArchiveDir";
	
	@Autowired
	private DataTemplateService dataTemplateService;
	
	@Autowired
	private FileReaderScheduler fileReaderScheduler;
	
	@Autowired
	private FileProcessingService fileProcessingService;
	
	@Autowired
	private DataReaderRuleFactory dataReaderRuleFactory;
	
	@Async
	public void execute(String sourcePath) {
		log.info("Entering execute Method of CustomFileWatcher ");
		
		Iterable<DataTemplate> dataTemplates = dataTemplateService.getTemplatesBySourcePath(sourcePath); 
		Path path = null;
		Path dbSrcPath = null;
		try {
			dbSrcPath = Paths.get(sourcePath);
			path = Paths.get(dbSrcPath.toUri());
			log.info("path to netwrok Drive {}",path.toString());
			File sharedFolder = path.toFile();
			/*File[] files = sharedFolder.listFiles(new FilenameFilter() {

				@Override
				public boolean accept(File dir, String name) {
					return name.endsWith(".txt");
				}});*/
			
			File[] files = sharedFolder.listFiles();
			
			if(files != null) {
				log.info("size of files {}", files.length);
				
				Arrays.sort(files, LastModifiedFileComparator.LASTMODIFIED_COMPARATOR);
				
				Stream<File> stream = Stream.of(files);
				stream.forEach(file -> {
					
					boolean isFileCopiedCompletely = checkIfFileCopied(file);
					
					if(isFileCopiedCompletely) {
						log.info("File copy completed {}",file.getName());
						DataTemplate dataTemplate = prepareFileProcessingData(dataTemplates, file.getName());
						
						if(dataTemplate != null) {
							log.info("file Name in INNER for loop {}", file.getName());
							boolean isFileAlreadyProcessed = fileProcessingService.isFileAlreadyProcessed(dataTemplate.getTemplateId(), file.getName());
							if(!isFileAlreadyProcessed) {
								
								IDataReader dataReader = dataReaderRuleFactory.getDataProcessingClass(dataTemplate.getSourceType());
								dataReader.processFile(dataTemplate, file);
								
								//fileReaderScheduler.processFile(dataTemplate, file);
							} else {
								log.info("File Already processed {}",file.getName());
								
								boolean isFileProcessingCompleted = fileProcessingService.isFileProcessingCompleted(dataTemplate.getTemplateId(), file.getName());
								if(isFileProcessingCompleted) {
									fileProcessingService.moveFile(file, fileProcessingService.getDestinationDirPath(dataTemplate.getSourcePath(), FILE_ARCHIVE_FOLDER_NAME));
									fileProcessingService.deleteFile(file);
								}
							}
						} else {
							log.info("No Template found in DataBase for given file -> {}",file.getName());
						}
					} else {
						log.info("File copy is in progress {}",file.getName());
					}
					
				});
				
				
			} else {
				log.info("No files found at this moment in Network drive ");
			}
			log.info("Exiting execute Method of CustomFileWatcher ");
			
		} catch(Exception ex) {
			ex.printStackTrace();
			log.error("Error occured while processing sourcePath = " + sourcePath, ex);
		}
	}
	
	private DataTemplate prepareFileProcessingData(Iterable<DataTemplate> dataTemplates, String fileName) {
		log.info("Entering method prepareFileProcessingData ");
		DataTemplate dataTemplate = null;
		Iterator<DataTemplate> itr = dataTemplates.iterator();
		int counter = 0;
		while(itr.hasNext()) {
			dataTemplate = itr.next();
			if(fileName.startsWith(dataTemplate.getSourceName()) && dataTemplate.getSourceType().equalsIgnoreCase(fileName.substring(fileName.lastIndexOf('.')+1))) {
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
	
	private boolean checkIfFileCopied(File file) {
		log.info(" file Name for copy completed check {} ",file.getName());
		boolean isFileCopyCompleted = false;
		RandomAccessFile ran = null;
		try {
			ran = new RandomAccessFile(file, "r");
			isFileCopyCompleted =  true;
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			log.info("file copy is in progress for {}",file.getName());
			
		} finally {
            if(ran != null) try {
                ran.close();
            } catch (IOException ex) {
            	log.info("Exception while checking for file copy completed or not ");  
            }

            ran = null;
        }
		
		return isFileCopyCompleted;
	}
}
