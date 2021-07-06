package com.cantor.cfsecured.datahub.service;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.model.TemplateFields;

@Service
public interface FixXmlProcessingService {

boolean isFileAlreadyProcessed(Integer templateId, String fileName);
	
	void readFile(File latestFile, DataTemplate dataTemplate);
	
	boolean isValidFileFormat(String[] headers, List<TemplateFields> templateFields);
	
	boolean isValidRecord(List<TemplateFields> templateFields, String[] nextLine);
	
	void copyFile(File sourceFile);
	
	void moveFile(File latestFile, Path destinationDir);
	
	void deleteFile(File latestFile);
	
	DataEvent save(DataEvent fileDescriptor);
	
	Path getDestinationDirPath(String sourceDir, String newFolderName);
}
