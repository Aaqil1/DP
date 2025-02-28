package com.cantor.cfsecured.datahub.service;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.TemplateFields;

@Service
public interface FileProcessingService {

	File getLatestFile(String sharedFolderLocation, String fileName) throws URISyntaxException;
	
	boolean isFileAlreadyProcessed(Integer templateId, String fileName);
	
	boolean isFileProcessingCompleted(Integer templateId, String fileName);
	
	void readFile(File latestFile, DataTemplate dataTemplate);
	
	boolean isValidFileFormat(String[] headers, List<TemplateFields> templateFields);
	
	boolean isValidRecord(List<TemplateFields> templateFields, String[] nextLine);
	
	void moveFile(File latestFile, Path destinationDir);
	
	void deleteFile(File latestFile);
	
	DataEvent save(DataEvent fileDescriptor);
	
	Path getDestinationDirPath(String sourceDir, String newFolderName);

	DataEventTask populateTemplateEventTask(Integer eventId, String jsonMsg, String status, String statusDescription);

	String[] getBusinessDateFromFileName(String fileName, String fileNamePrefix);

	DataEvent createDataEvent(File latestFile, DataTemplate dataTemplate, String[] dateTimeArr);

	DataEventTask createDataEventTask(Integer eventId, String jsonMsg, String status, String statusDescription);
	
	
}
