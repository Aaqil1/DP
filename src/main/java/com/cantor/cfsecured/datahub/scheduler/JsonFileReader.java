package com.cantor.cfsecured.datahub.scheduler;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.FileProcessingService;
import com.cantor.cfsecured.datahub.service.IDataReader;

import lombok.extern.slf4j.Slf4j;


@Component
@Scope("prototype")
@Slf4j
public class JsonFileReader extends IDataReader{
	
	private DataEventTaskRepository dataEventTaskRepository;
	
	private FileProcessingService fileProcessingService;
	
	public static final String ARCHIVE_PATH = "archive";
	public static final String ERROR_PATH = "error";
	
	@Autowired
	public JsonFileReader(DataEventTaskRepository dataEventTaskRepository,
			FileProcessingService fileProcessingService) {
		this.dataEventTaskRepository = dataEventTaskRepository;
		this.fileProcessingService = fileProcessingService;
	}
	
	@Override
	public void processFile(DataTemplate dataTemplate, File latestFile) {
		
		String[] dateTimeArr = fileProcessingService.getBusinessDateFromFileName(latestFile.getName(),dataTemplate.getSourceName());
		String status = null;
		String statusDescription = null;
		Integer counter = 0;
		long startTime = System.currentTimeMillis();
		long endTime = 0;
		
		File archiveFolder = new File(dataTemplate.getSourcePath() + File.separator + ARCHIVE_PATH);

		if (!archiveFolder.exists()) {
			archiveFolder.mkdirs();
		}
		
		DataEvent dataEvent = fileProcessingService.createDataEvent(latestFile, dataTemplate, dateTimeArr);
		DataEvent persistedObj = fileProcessingService.save(dataEvent);
		log.info("****** Data Event Created. Event ID : {} **********************",persistedObj.getEventId());
		
		try {
			
		Path targetPath = getDestinationDirPath(dataTemplate.getSourcePath(), ARCHIVE_PATH);
		
		BufferedReader reader = new BufferedReader(new FileReader(latestFile));
		String line = reader.readLine();
		
		List<DataEventTask> dataEventTaskList = new ArrayList<DataEventTask>();

		while (line != null) {
			try {

				counter++;
				status = DataPublisherConstants.DB_STATUS_PUBLISHED;
				statusDescription = DataPublisherConstants.DB_STATUS_DESCRIPTION;
				JSONObject jsonObj = new JSONObject(line);
				jsonObj.put(DataPublisherConstants.JSON_TEMPLATE_ID, dataTemplate.getTemplateId());
				DataEventTask dataEventTask = fileProcessingService.createDataEventTask(persistedObj.getEventId(), jsonObj.toString(), status,
						statusDescription);
				dataEventTaskList.add(dataEventTask);

				line = reader.readLine();
			} catch (Exception e) {

				log.error(" Error in reading json message {}", e);
				log.info("Error in converting the message {}", line);
			}

		}
		dataEventTaskRepository.saveAll(dataEventTaskList);
		reader.close();

		dataEvent.setStatusDescription(
				"File reading is Completed for fileName " + latestFile.getName() + " and TemplatedId "
						+ dataTemplate.getTemplateId() + " with Number of records = " + (counter));
		dataEvent.setStatus(DataPublisherConstants.DB_STATUS_COMPLETED);
		endTime = System.currentTimeMillis();
		dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
		dataEvent.setTimeTotal(endTime - startTime);
		fileProcessingService.save(dataEvent);
		
		Files.move(latestFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
		log.info("File {} has been moved to archive ", latestFile.getName());

		
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public Path getDestinationDirPath(String sourceDir, String newFolderName) {
		Path dbSrcPath = Paths.get(sourceDir);
		log.info("source path  {} New Folder name {}", dbSrcPath.toString(), newFolderName);
		Path path = Paths.get(dbSrcPath.toUri());
		Path newDestination = Paths.get(path.toString() + File.separator + newFolderName);
		if (!Files.exists(newDestination)) {
			try {
				newDestination = Files.createDirectories(newDestination);
			} catch (IOException e) {
				log.error("Error while creating the Driectory {} under sourcePath {}", newFolderName, sourceDir);
				e.printStackTrace();
			}
		}
		return newDestination;
	}
	
}
