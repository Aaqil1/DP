package com.cantor.cfsecured.datahub.watcher;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.apache.commons.io.comparator.LastModifiedFileComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.cantor.cfsecured.datahub.AsyncExecutionConfig;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.DataReaderRuleFactory;
import com.cantor.cfsecured.datahub.service.DataTemplateService;
import com.cantor.cfsecured.datahub.service.FileProcessingService;
import com.cantor.cfsecured.datahub.service.IDataReader;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CustomFileWatcher {

	private static final String FILE_ARCHIVE_FOLDER_NAME = "ArchiveDir";
	
	@Autowired
	private DataTemplateService dataTemplateService;
	
	@Autowired
	private FileProcessingService fileProcessingService;
	
	@Autowired
	private DataReaderRuleFactory dataReaderRuleFactory;
	
	@Autowired
	private AsyncExecutionConfig asyncExecutionConfig;
	
	private Set<String> processingFilesSet = new HashSet<String>();
	
	
	@Async
	public void execute(String sourcePath) {
		log.info("Entering execute Method of CustomFileWatcher ");
	
		Iterable<DataTemplate> dataTemplates = dataTemplateService.getTemplatesBySourcePath(sourcePath); 
		List<String> validFiles = getValidTemplateSourceName(dataTemplates);
		
		Path path = null;
		Path dbSrcPath = null;
		
	
		try {
			dbSrcPath =  Paths.get(sourcePath);
			path = Paths.get(dbSrcPath.toUri());
			File sharedFolder = path.toFile();
			File[] files = sharedFolder.listFiles(new FilenameFilter() {
				
				@Override
				public boolean accept(File dir, String name) { 
	
					String matchFile = validFiles.stream().filter(fileExp -> name.matches(fileExp)).findAny().orElse(null);
					String fileNameBegins = validFiles.stream().filter(fileExp -> name.startsWith(fileExp)).findAny().orElse(null);
				//	return validFiles.stream().anyMatch(name::startsWith) ;
					return matchFile != null ||fileNameBegins != null;
				}
			});
			
			
			if(files != null  && files.length > 0) {
				Arrays.sort(files, LastModifiedFileComparator.LASTMODIFIED_COMPARATOR);
				
				Stream<File> stream = Stream.of(files);
				stream.forEach(file -> {
					if ( !processingFilesSet.contains(file.getName()) && checkIfFileCopied(file)) {
						DataTemplate dataTemplate = prepareFileProcessingData(dataTemplates, file.getName());
						if(dataTemplate != null) {
								boolean isFileAlreadyProcessed = fileProcessingService.isFileAlreadyProcessed(dataTemplate.getTemplateId(), file.getName());
								if(!isFileAlreadyProcessed) {
									processingFilesSet.add(file.getName());
									IDataReader dataReader = dataReaderRuleFactory.getDataProcessingClass(dataTemplate.getSourceType());
									dataReader.processFile(dataTemplate, file);
									
								} else {
									log.info("File Already processed {}",file.getName());
									
									boolean isFileProcessingCompleted = fileProcessingService.isFileProcessingCompleted(dataTemplate.getTemplateId(), file.getName());
									if(isFileProcessingCompleted) {
										if (file.exists()) {
											fileProcessingService.moveFile(file, fileProcessingService.getDestinationDirPath(dataTemplate.getSourcePath(), FILE_ARCHIVE_FOLDER_NAME));
											fileProcessingService.deleteFile(file);
										}
										processingFilesSet.remove(file.getName());
									}
								}
							} else {
								log.info("No Template found in DataBase for given file -> {}",file.getName());
							}
						}
				});
				
			} else {
				log.info("No files found at this moment in Network drive ");
			}
			if (asyncExecutionConfig.getAsyncExecutor() instanceof ThreadPoolTaskExecutor) {
				ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) asyncExecutionConfig.getAsyncExecutor();
				log.info(" CF Executor active count -----> {} ", executor.getActiveCount() + ":" + executor.getPoolSize());
				
			}
		} catch(Exception ex) {
			ex.printStackTrace();
			log.error("Error occured while processing sourcePath = " + sourcePath, ex);
		}
	}
	
	private DataTemplate prepareFileProcessingData(Iterable<DataTemplate> dataTemplates, String fileName) {
		log.info("Entering method prepareFileProcessingData ");
		
		Optional<DataTemplate> optionalTemplate = StreamSupport.stream(dataTemplates.spliterator(), Boolean.FALSE)
		.filter(template-> ((fileName.startsWith(template.getSourceName())) || (fileName.matches(template.getSourceName()))) &&
				template.getSourceType().equalsIgnoreCase(fileName.substring(fileName.lastIndexOf('.')+1))).findFirst();
		
		return optionalTemplate.orElse(null);
		
	}
	
	private List<String> getValidTemplateSourceName(Iterable<DataTemplate> dataTemplates) {
		return StreamSupport.stream(dataTemplates.spliterator(), Boolean.FALSE)
				.map(DataTemplate::getSourceName).collect(Collectors.toList());
		
	}
	
	
	private boolean checkIfFileCopied(File file) {
		log.info(" file Name for copy completed check {} ",file.getName());
		boolean isFileCopyCompleted = false;
		RandomAccessFile ran = null;
		try {
			ran = new RandomAccessFile(file, "rwd");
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
