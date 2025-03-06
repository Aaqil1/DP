package com.cantor.cfsecured.datahub.scheduler;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.service.DataEventTaskService;
import com.cantor.cfsecured.datahub.service.IDataReader;
import com.cantor.cfsecured.datahub.utils.DateUtils;
import com.cantor.cfsecured.datahub.utils.FileUtils;

import lombok.extern.slf4j.Slf4j;


@Component
@Scope("prototype")
@Slf4j
public class JsonFileReader extends IDataReader{
	
	private DataEventTaskService dataEventTaskService;
	
	private DataEventService dataEventService;
	
	public static final String ARCHIVE_PATH = "archive";
	public static final String ERROR_PATH = "error";
	
	@Autowired
	public JsonFileReader(DataEventTaskService dataEventTaskService,
			DataEventService dataEventService) {
		this.dataEventTaskService = dataEventTaskService;
		this.dataEventService = dataEventService;
	}
	
	@Override
	public void processFile(DataTemplate dataTemplate, File latestFile) {
		
		String[] dateTimeArr = FileUtils.getBusinessDateFromFileName(latestFile.getName(),dataTemplate.getSourceName());
		String status = null;
		String statusDescription = null;
		Integer counter = 0;
		long startTime = System.currentTimeMillis();
		long endTime = 0;
		
		DataEvent dataEvent = dataEventService.createDataEvent(latestFile, dataTemplate);
		setBusinessDateAndEventType(dataEvent, dateTimeArr, dataTemplate.getFrequencyOverride());
		
		DataEvent persistedObj = dataEventService.save(dataEvent);
		
		try {
			
		Path targetPath = FileUtils.getDestinationDirPath(dataTemplate.getSourcePath(), ARCHIVE_PATH);
		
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
				DataEventTask dataEventTask = dataEventTaskService.createDataEventTask(persistedObj.getEventId(), jsonObj.toString(), status,
						statusDescription);
				dataEventTaskList.add(dataEventTask);

				line = reader.readLine();
			} catch (Exception e) {

				log.error(" Error in reading json message {}", e);
				log.info("Error in converting the message {}", line);
			}

		}
		dataEventTaskService.saveTasks(dataEventTaskList);
		reader.close();

		dataEvent.setStatusDescription(
				"File reading is Completed for fileName " + latestFile.getName() + " and TemplatedId "
						+ dataTemplate.getTemplateId() + " with Number of records = " + (counter));
		dataEvent.setStatus(DataPublisherConstants.DB_STATUS_COMPLETED);
		endTime = System.currentTimeMillis();
		dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
		dataEvent.setTimeTotal(endTime - startTime);
		dataEventService.save(dataEvent);
		
		FileUtils.moveFile(latestFile.getAbsoluteFile(), targetPath);
		FileUtils.deleteFile(latestFile.getAbsoluteFile());
		log.info("File {} has been moved to archive ", latestFile.getName());

		
		} catch (IOException e) {
			log.error("Error reading the file ... {}",latestFile );
			e.printStackTrace();
		}
	}
	
	private void setBusinessDateAndEventType(DataEvent dataEvent, String[] dateTimeArr, String frequencyOverride) {
		
		dataEvent.setBusinessDate(DateUtils.getBusinessDate(dateTimeArr[0]));
		if (StringUtils.hasText(frequencyOverride)) {
			// need to override the freq irrespective of the filename
			dataEvent.setEventType(frequencyOverride.trim());
		} else {
			if(dateTimeArr.length > 1) {
				//below if condition is added to handle Risk_Price files to mark them as EOD.
				if(DataPublisherConstants.RISK_PRICE_TIME_PART_LENGTH <= dateTimeArr[1].length()) {
					dataEvent.setEventType(DataPublisherConstants.EVENT_TYPE_EOD);
				} else {
					dataEvent.setEventType(DataPublisherConstants.EVENT_TYPE_INTRA);
				}
			} else {
				dataEvent.setEventType(DataPublisherConstants.EVENT_TYPE_EOD);
			}
		}
	}
	
	
}
