package com.cantor.cfsecured.datahub.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;

import com.cantor.cfsecured.datahub.model.*;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import org.apache.kafka.clients.producer.Producer;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventRepository;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.dao.TemplateFieldsRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.model.ETFClassification;
import com.cantor.cfsecured.datahub.model.TemplateFields;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class FileProcessingServiceImpl implements FileProcessingService {

	private static final String FILE_ARCHIVE_FOLDER_NAME = "ArchiveDir";

	private static final String ERROR_FILE_FOLDER_NAME = "ErrorFileDir";

	private static final String ETF_LOOKUP_STARTCODE = "03";

	private static final String ETF_FILE_SOURCE = "ETF";

	private static final String ATTRIBUTE_ETF_SOURCETYPE = "sourceType";

	private static final String ATTRIBUTE_ETF_ASSETCLASSTYPE = "AssetClassType";

	private static final String ETF_ASSETCLASSTYPE = "Equity";
	
	private Integer publishedTaskId ;

	@Autowired
	private TemplateFieldsRepository templateFieldsRepository;

	@Autowired
	private DataEventRepository dataEventRepository;

	@Autowired
	private DataEventTaskRepository dataEventTaskRepository;

	@Autowired
	private KafkaPublisherService kafkaPublisherService;

	@Autowired
	private ETFSecuritiesService etfSecuritiesService;
	
	@Autowired
	private LoggingService loggingService;

	private Integer recordCount = 0;	
	
	@Override
	public File getLatestFile(String sharedFolderLocation, String fileName) throws URISyntaxException {		

		File sharedFolder = new File(new URI("file://" + sharedFolderLocation));

		File[] files = sharedFolder.listFiles(new FilenameFilter() {

			@Override
			public boolean accept(File dir, String name) {
				// TODO Auto-generated method stub
				return name.startsWith(fileName) && name.endsWith(".txt");
			}
		});
		if (files == null || files.length == 0) {
			return null;
		}
		File lastModifiedFile = files[0];
		for (int i = 0; i < files.length; i++) {
			if (lastModifiedFile.lastModified() < files[i].lastModified()) {
				lastModifiedFile = files[i];
			}
		}		
		return lastModifiedFile;

	}

	@Override
	public void readFile(File latestFile, DataTemplate dataTemplate) {
	
		final CSVParser parser;
		
		boolean isEtfFile = latestFile.getName().contains("ETF");
		Iterable<ETFClassification> etfClassifications = etfSecuritiesService.getAllEtfSecurities();
		if (!isEtfFile) {

			parser = new CSVParserBuilder()
					// .withSeparator('|')
					.withSeparator(dataTemplate.getDataDelimeter()).withIgnoreQuotations(false).build();
		} else {

			parser = new CSVParserBuilder().withIgnoreQuotations(false).build();
		}

		CSVReader csvReader = null;
		long startTime = System.currentTimeMillis();
		long endTime = 0;
		DataEvent dataEvent = new DataEvent();
		dataEvent.setTemplateId(dataTemplate.getTemplateId());
		dataEvent.setFileName(latestFile.getName());
		dataEvent.setStatus(DataPublisherConstants.DB_STATUS_PROCESSING);
		dataEvent.setStatusDescription("File reading is in progress for fileName " + latestFile.getName()
				+ " and TemplatedId " + dataTemplate.getTemplateId());
		//dataEvent.setBusinessDate(new java.sql.Date(System.currentTimeMillis()));
		dataEvent.setCreationTime(new Date(System.currentTimeMillis()));
		dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
		dataEvent.setLastModifiedBy("SYSTEM");
		
		setBusinessDateAndEventType(dataEvent, latestFile.getName(), dataTemplate.getSourceName(), dataTemplate.getFrequencyOverride());
		
		DataEvent persistedObj = save(dataEvent);
		
		List<DataEventTask> dataEventTaskList = new ArrayList<DataEventTask>();
		
		String status = null;
		String statusDescription = null;
		boolean fileReadingSuccessful = false;
		boolean errorReadingFile = false;
		boolean publishingSuccessful = false;
		

		try {
			
			DataTemplateProperties templateProperties = null;
			
			if(StringUtils.hasText(dataTemplate.getProperties())) {
				templateProperties = ObjectMapperUtil.readValues(dataTemplate.getProperties(),
					DataTemplateProperties.class);
			}
			
			CSVReaderBuilder builder = new CSVReaderBuilder(new FileReader(latestFile))
					.withCSVParser(parser);
			
			if(templateProperties != null && StringUtils.hasText(templateProperties.getSkipHeaders())) {
				Integer skipHeaderCount = Integer.parseInt(templateProperties.getSkipHeaders());
				builder.withSkipLines(skipHeaderCount);
			}		
			csvReader = builder.build();		

			List<TemplateFields> templateFields = templateFieldsRepository
					.findByTemplateid(dataTemplate.getTemplateId());
			if (!isEtfFile && (templateFields == null || templateFields.isEmpty())) {
				log.info("No Templated Fields found for given template Id {}", dataTemplate.getTemplateId());
				// code to populated the record with status=Failed
				status = DataPublisherConstants.DB_STATUS_FAILED;
				statusDescription = "No Templated Fields found for given template Id " + dataTemplate.getTemplateId();
				endTime = System.currentTimeMillis();
				dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
				dataEvent.setStatus(status);
				dataEvent.setStatusDescription(statusDescription);
				dataEvent.setTimeTotal(endTime - startTime);
				save(dataEvent);
				return;

			} else if (isEtfFile) {
				// code to populated the record with status=Failed
				status = DataPublisherConstants.DB_STATUS_PROCESSING;
				statusDescription = "No Templated Fields found for given template Id " + dataTemplate.getTemplateId();
				endTime = System.currentTimeMillis();
				dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
				dataEvent.setStatus(status);
				dataEvent.setStatusDescription(statusDescription);
				dataEvent.setTimeTotal(endTime - startTime);
				save(dataEvent);
			}
			int index = latestFile.getName().lastIndexOf('.');
			boolean isValidFileExt = dataTemplate.getSourceType()
					.equalsIgnoreCase(latestFile.getName().substring(index + 1));			
			boolean isValidFile;

			if (!isEtfFile) {
				isValidFile = isValidFileFormat(csvReader.peek(), templateFields);
			} else {
				isValidFile = true;
			}

			String[] nextLine = null;
			Integer counter = 0;
			if (isValidFile && isValidFileExt) {
				
				/*// below if block is being added to handle the ETF file which is not having any header.
				// it starts having data only in the first row.
				
				if(latestFile.getName().startsWith(DataPublisherConstants.EXCLUDE_HEADER_FILE_C01_ETF)) {
					counter++;
				}*/
				
				if(isEtfFile) {
					counter = readETFFile(dataTemplate, etfClassifications, csvReader, persistedObj,
						dataEventTaskList,  templateFields);  ///end while
				}else {
					counter = readNonETFFile( templateProperties, csvReader, persistedObj,
							 dataEventTaskList,  templateFields);
				}
				log.info(" {} Number of records are read in the {} file , ",(counter-1), latestFile.getName());
				Iterable<DataEventTask> dataEventTaskListInserted =  dataEventTaskRepository.saveAll(dataEventTaskList);
				log.info(" Publishing the file content to  KAFKA after file reading for {} ",(System.currentTimeMillis()- startTime));
				
				if( !Constants.DB_PROTOCOL.equals(dataTemplate.getDistributionType())
						&& !Constants.REST.equals(dataTemplate.getDistributionType())) {					

					loggingService.startLog(dataTemplate.getTemplateName(), dataTemplate.getTemplateId(),
							String.valueOf(dataEvent.getBusinessDate()), dataEvent.getEventId());

						Producer<String, String> producer = kafkaPublisherService.initialize();
						StreamSupport.stream(dataEventTaskListInserted.spliterator(), Boolean.FALSE)
							.filter(task-> DataPublisherConstants.DB_STATUS_PUBLISHED.equals(task.getStatus()))
							.forEach(dataEventTask ->{
									recordCount++;
									if (recordCount % 100 == 0)
										loggingService.displayLogs(dataTemplate.getTemplateName(),
												dataTemplate.getTemplateId(),
												String.valueOf(dataEvent.getBusinessDate()), dataEvent.getEventId(),
												recordCount);

									String updatedJson = getUpdatedJson(dataEventTask, dataEventTask.getJsonMsg());
								kafkaPublisherService.sendMsgToKafka(producer,dataTemplate.getDistributionInfo(), updatedJson);
								publishedTaskId = dataEventTask.getTaskId();
							});
						
						kafkaPublisherService.flushData(producer);	
						log.info("Flush all data on the topic ");
						kafkaPublisherService.closeProducer(producer);
						publishingSuccessful = true;
					
				}		

				dataEvent.setStatusDescription(
						"File reading is Completed for fileName " + latestFile.getName() + " and TemplatedId "
								+ dataTemplate.getTemplateId() + " with Number of records = " + (counter - 1));
				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_COMPLETED);
				endTime = System.currentTimeMillis();
				dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
				dataEvent.setTimeTotal(endTime - startTime);
				save(dataEvent);
				
				fileReadingSuccessful = true;

			} else {
				
				log.info("Either Invalid file format or invalid File Extention");
				dataEvent.setStatusDescription("File reading is Failed for fileName " + latestFile.getName()
						+ " and TemplatedId " + dataTemplate.getTemplateId());
				endTime = System.currentTimeMillis();
				dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
				dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
				dataEvent.setTimeTotal(endTime - startTime);
				save(dataEvent);
				if (isValidFileExt) {
					errorReadingFile = true;

				}
			}
			recordCount = 0;
			loggingService.endLog(dataTemplate.getTemplateName(), dataTemplate.getTemplateId(),
					String.valueOf(dataEvent.getBusinessDate()), dataEvent.getEventId());			

		} catch (Exception e) {
			e.printStackTrace();
			dataEvent.setStatus(DataPublisherConstants.DB_STATUS_FAILED);
			String description = e.getMessage();
			if(description != null && description.length() > 150) {
				dataEvent.setStatusDescription(description.substring(0, 150));	
			} else {
				dataEvent.setStatusDescription(description);
			}
			endTime = System.currentTimeMillis();
			dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
			dataEvent.setTimeTotal(endTime - startTime);
			save(dataEvent);
			e.printStackTrace();

		} finally {
			
			try {
				csvReader.close();
			} catch (IOException e) {
				log.error("Exception while closing the csvReader ");
				e.printStackTrace();
			}
			
			if(!publishingSuccessful  && !Constants.DB_PROTOCOL.equals(dataTemplate.getDistributionType())) {
				dataEventTaskRepository.updateDataEventTask(Constants.FAILED, Constants.TASK_PUBLISHER_ERROR,
						publishedTaskId , Constants.PUBLISHED);
				log.info("Marking tasks as failed as the kafka publishing failed ");
				
			}
			publishedTaskId = 0;
		}

		if (fileReadingSuccessful) {
			// move the file to Archive directory, After successful reading.
			Path path = getDestinationDirPath(dataTemplate.getSourcePath(), FILE_ARCHIVE_FOLDER_NAME);
			moveFile(latestFile, path);
			deleteFile(latestFile);
		}
		if (errorReadingFile) {
			// move valid extension file to error directory, if the file reading is failed.
			Path path = getDestinationDirPath(dataTemplate.getSourcePath(), ERROR_FILE_FOLDER_NAME);
			moveFile(latestFile, path);
			deleteFile(latestFile);
		}
	}


	private Integer readETFFile(DataTemplate dataTemplate,
			Iterable<ETFClassification> etfClassifications, CSVReader csvReader, DataEvent persistedObj,
			List<DataEventTask> dataEventTaskList, 
			List<TemplateFields> templateFields) throws IOException {
		String[] nextLine;
		Integer counter = 0;
		String status = null;
		String statusDescription = null;
		
		while ((nextLine = csvReader.readNext()) != null) {
			// nextLine[] is an array of values from the line
			counter++;
			if (counter == 1) {
				continue;
			}

			boolean isValidRecord = isValidEtfLine(nextLine, etfClassifications);// true;

			String jsonMsg;
			
			if (isValidRecord) {
				jsonMsg = getTheJSONStringETF(dataTemplate.getTemplateId(), templateFields, nextLine);
					
			} else {
				continue;
			}
		
			if (isValidRecord) {
				// code to populated the record with status=Processed
				status = DataPublisherConstants.DB_STATUS_PUBLISHED;
				statusDescription = "Valid record found as required fields are Present";

			} else {
				// This block is to cover the Invalid record found scenario.
				log.info("Invalid record found as required fields are missing ");

				// code to populated the record with status=Failed
				status = DataPublisherConstants.DB_STATUS_FAILED;
				statusDescription = "Invalid record found as required fields are missing ";
			}

			DataEventTask dataEventTask = createDataEventTask(persistedObj.getEventId(), jsonMsg, status,
					statusDescription);
			dataEventTaskList.add(dataEventTask);
			
		}
		return counter;
	}

	private Integer readNonETFFile(DataTemplateProperties templateProperties,
			 CSVReader csvReader, DataEvent persistedObj,
			List<DataEventTask> dataEventTaskList, 
			List<TemplateFields> templateFields) throws IOException {
		
		String[] nextLine;
		Integer counter = 0;
		String status = null;
		String statusDescription = null;
		List<String[]> contents = csvReader.readAll();
		List<String[]> readElements = new ArrayList<>(contents);
		
		boolean headersSkip = templateProperties != null && StringUtils.hasText(templateProperties.getSkipHeaders());
		boolean footersSkip = templateProperties != null && StringUtils.hasText(templateProperties.getSkipFooter());
		
		if (footersSkip) {
			
			Integer footer = Integer.parseInt(templateProperties.getSkipFooter())  ;
			
			if (contents.size() > footer) {
				
				int total = contents.size() - footer;
				
				readElements.clear();
				readElements.addAll(contents.subList(0, total));
			}
		}
		
		Iterator<String[]> elementIterator = readElements.iterator();
		
		while (elementIterator.hasNext() && 
				(nextLine = elementIterator.next()) != null) {
			// nextLine[] is an array of values from the line
			counter++;
			if (counter == 1 && !headersSkip) {
				continue;
			}

			boolean isValidRecord = isValidRecord(templateFields, nextLine);

			if(!isValidRecord){
				continue;
			}

			String jsonMsg = getTheJSONString(persistedObj, templateFields, nextLine);
			
			if (isValidRecord) {
				// code to populated the record with status=Processed
				status = DataPublisherConstants.DB_STATUS_PUBLISHED;
				statusDescription = "Valid record found as required fields are Present";

			} else {
				// This block is to cover the Invalid record found scenario.
				log.info("Invalid record found as required fields are missing ");

				// code to populated the record with status=Failed
				status = DataPublisherConstants.DB_STATUS_FAILED;
				statusDescription = "Invalid record found as required fields are missing ";
			}

			DataEventTask dataEventTask = createDataEventTask(persistedObj.getEventId(), jsonMsg, status,
							statusDescription);
			dataEventTaskList.add(dataEventTask);
			
		}
		return counter;
	}

	private String getEventType(File latestFile) {
		String[] filenameSplits = latestFile.getName().split("_");
		String lastElementFromArray = filenameSplits[filenameSplits.length - 1].replace(".txt", "");

		if (lastElementFromArray.length() == 6)
			return DataPublisherConstants.EVENT_TYPE_INTRA;
		else
			return DataPublisherConstants.EVENT_TYPE_EOD;
	}

	@SuppressWarnings("deprecation")
	private java.sql.Date getBuisnessDate(File latestFile, String eventType) {
		String[] filenameSplits = latestFile.getName().split("_");

		String lastElementFromArray = filenameSplits[filenameSplits.length - 1].replace(".txt", "");
		String dateStrng = null;
		java.sql.Date buisnessDt = null;
		if (eventType.equals(DataPublisherConstants.EVENT_TYPE_INTRA)) {
			dateStrng = filenameSplits[filenameSplits.length - 2];

			Calendar cal = Calendar.getInstance();
			cal.set(Integer.parseInt(dateStrng.substring(0, 4)), Integer.parseInt(dateStrng.substring(4, 6)) - 1,
					Integer.parseInt(dateStrng.substring(6)));
			buisnessDt = new java.sql.Date(cal.getTimeInMillis());

		} else {
			dateStrng = lastElementFromArray;

			Calendar cal = Calendar.getInstance();
			cal.set(Integer.parseInt(dateStrng.substring(0, 4)), Integer.parseInt(dateStrng.substring(4, 6)) - 1,
					Integer.parseInt(dateStrng.substring(6)));
			buisnessDt = new java.sql.Date(cal.getTimeInMillis());

		}
		return buisnessDt;
	}

	@Override
	public void copyFile(File sourceFile) {
		String destDir = "C:\\Users\\AG100152\\FileCopyTesting";
		InputStream is = null;
		OutputStream os = null;
		try {
			is = new FileInputStream(sourceFile);
			File outFile = new File(destDir + File.separatorChar + sourceFile.getName());
			log.info("output file name {}", outFile);
			os = new FileOutputStream(outFile);

			byte[] buffer = new byte[1024 * 4];
			int length;
			while ((length = is.read(buffer)) > 0) {
				os.write(buffer, 0, length);
			}

		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				is.close();
				os.close();
			} catch (IOException e) {
				e.printStackTrace();
			}

		}
	}

	private String getTheJSONString(DataEvent event, List<TemplateFields> templateFieldFields, String[] nextLine) {
	
		JSONObject obj = new JSONObject();
		try {
			// By default add the templateId, eventId and taskId in JSON to every message to
			// be used at consumer part.
			obj.put(DataPublisherConstants.JSON_TEMPLATE_ID, String.valueOf(event.getTemplateId()));
			obj.put(DataPublisherConstants.JSON_BUSINESS_DATE, event.getBusinessDate());
			int counter = 0;
			for (String dataString : nextLine) {
				// below condition was added to handle RPrice files which is having different
				// columns compare to other files.
				if (templateFieldFields.get(counter).getFieldseq() == 0) {
					log.info("This column {} from file has to skip and it should not be part of JSON ",
							templateFieldFields.get(counter).getFieldname());
					counter++;
					continue;
				}

				obj.put(templateFieldFields.get(counter).getFieldname(), dataString);

				counter++;
			}
		} catch (JSONException e) {
			log.error("Exception while generationg JSON String ");
			e.printStackTrace();
		}

		return obj.toString();
	}

	@Override
	public boolean isFileAlreadyProcessed(Integer templateId, String fileName) {
		List<DataEvent> dataEvents = dataEventRepository.getFileProcessingStatus(templateId, fileName);
		boolean isGettingProcessed = false;
		for (DataEvent dataEvent : dataEvents) {
			String status = dataEvent.getStatus();
			if (status != null && (status.equals(DataPublisherConstants.DB_STATUS_PROCESSING)
					|| (status.equals(DataPublisherConstants.DB_STATUS_COMPLETED)))) {
				isGettingProcessed = true;
				break;
			}
		}
		return isGettingProcessed;
	}
	
	@Override
	public boolean isFileProcessingCompleted(Integer templateId, String fileName) {
		List<DataEvent> dataEvents = dataEventRepository.getFileProcessingStatus(templateId, fileName);
		boolean isGettingProcessed = false;
		for (DataEvent dataEvent : dataEvents) {
			String status = dataEvent.getStatus();
			if (status != null && (status.equals(DataPublisherConstants.DB_STATUS_COMPLETED))) {
				isGettingProcessed = true;
				break;
			}
		}
		return isGettingProcessed;
	}

	@Override
	public DataEvent save(DataEvent dataEvent) {
		DataEvent persistedObj = dataEventRepository.save(dataEvent);
		return persistedObj;
	}

	@Override
	public boolean isValidFileFormat(String[] headers, List<TemplateFields> templateFields) {	
		
		if (headers != null && headers.length == templateFields.size()) {
			return true;
		}

		log.info("Exiting method isValidFileFormat : Mismatch in required number of columns -> invalid file case ");
		return false;
	}

	@Override
	public void moveFile(File latestFile, Path destinationDir) {	

		File destFile = null;
		InputStream inStream = null;
		OutputStream outStream = null;

		try {

			/*
			 * Path dbSrcPath = Paths.get(destinationDir);
			 * 
			 * Path path = Paths.get(dbSrcPath.toUri());
			 */

			// destFile = new File(destinationDir+File.separator+latestFile.getName());
			destFile = new File(destinationDir + File.separator + latestFile.getName());
			inStream = new FileInputStream(latestFile);
			outStream = new FileOutputStream(destFile);

			byte[] buffer = new byte[1024];
			int length;

			while ((length = inStream.read(buffer)) > 0) {

				outStream.write(buffer, 0, length);

			}

			inStream.close();
			outStream.close();
			log.info("File has been moved successfully to directory {} ", destinationDir);

		} catch (Exception e) {
			log.error("Exception caught while moving file to other directory ");
			e.printStackTrace();
		}
	}

	@Override
	public boolean isValidRecord(List<TemplateFields> templateFields, String[] nextLine) {
		boolean isValidRecord = true;
		TemplateFields templateField = null;
		if (nextLine.length != templateFields.size()) {
			isValidRecord = false;
			return isValidRecord;
		}
		for (int i = 0; i < templateFields.size(); i++) {
			templateField = templateFields.get(0);
			// below condition was added to handle RPrice files which is having different
			// columns compare to other files.
			if (templateField.getFieldseq() == 0) {
				continue;
			}
			if ("N".equals(templateField.getAllownullvalues())) {
				String data = nextLine[(templateField.getFieldseq() - 1)];
				if (data == null || "null".equals(data) || data.trim().length() == 0 ) {
					isValidRecord = false;
					log.info("This record is invalid as it is missing value for mandatory field {}"
							+ templateField.getFieldname());
					break;
				}
			}
		}
		return isValidRecord;
	}

	@Override
	public DataEventTask populateTemplateEventTask(Integer eventId, String jsonMsg, String status,
			String statusDescription) {
		DataEventTask dataEventTask = createDataEventTask(eventId, jsonMsg, status, statusDescription);
		dataEventTaskRepository.save(dataEventTask);
		return dataEventTask;
	}

	private DataEventTask createDataEventTask(Integer eventId, String jsonMsg, String status,
			String statusDescription) {
		DataEventTask dataEventTask = new DataEventTask();
		dataEventTask.setEventId(eventId);
		dataEventTask.setJsonMsg(jsonMsg);
		dataEventTask.setStatus(status);
		dataEventTask.setStatusDescription(statusDescription);
		dataEventTask.setCreationTime(new Date(System.currentTimeMillis()));
		dataEventTask.setLastModifiedTime(new Date(System.currentTimeMillis()));
		dataEventTask.setLastModifiedBy("SYSTEM");
		return dataEventTask;
	}

	@Override
	public void deleteFile(File latestFile) {
		Path fileDeletionPath = Paths.get(latestFile.getAbsolutePath());
		try {
			Files.delete(fileDeletionPath);
		} catch (IOException e) {
			log.error("Exception while deleting the File {}" + latestFile.getName());
			e.printStackTrace();
		}
	}

	@Override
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

	private String getUpdatedJson(DataEventTask dataEventTask, String jsonMsg) {
	
		JSONObject obj = new JSONObject(jsonMsg);
		try {
			obj.put(DataPublisherConstants.JSON_EVENT_ID, String.valueOf(dataEventTask.getEventId()));
			obj.put(DataPublisherConstants.JSON_TASK_ID, String.valueOf(dataEventTask.getTaskId()));
		} catch (JSONException ex) {
			log.error("Exception while generationg JSON String ");
			ex.printStackTrace();
		}

		//log.info("JSON to Publish  -> {}", obj.toString());
		
		return obj.toString();
	}
	
	private void setBusinessDateAndEventType(DataEvent dataEvent, String fileName, String fileNamePrefix, String frequencyOverride) {
		
		String[] dateTimeArr = getBusinessDateFromFileName(fileName,fileNamePrefix);
		
		dataEvent.setBusinessDate(getBusinessDate(dateTimeArr[0]));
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
	
	private java.sql.Date getBusinessDate(String dateString) {
		Calendar cal = Calendar.getInstance();
		cal.set(Integer.parseInt(dateString.substring(0, 4)), Integer.parseInt(dateString.substring(4, 6)) - 1,
				Integer.parseInt(dateString.substring(6)));
		log.debug("business Date {}", new java.sql.Date(cal.getTimeInMillis()));
		return new java.sql.Date(cal.getTimeInMillis());
	}

	private String[] getBusinessDateFromFileName(String fileName, String fileNamePrefix) {
		String dateTimeString;
		String[] dateTimeArr= {};
		try {
			dateTimeString = fileName.substring(fileNamePrefix.length()+1, fileName.indexOf("."));
			dateTimeArr = dateTimeString.split("_");
			return dateTimeArr;
		}catch(Exception e) {
			Pattern pattern = Pattern.compile(fileNamePrefix);
	        
	        Matcher matcher = pattern.matcher(fileName);
	        
	        if(matcher.find()) {
	            dateTimeString=matcher.group(2);
	            dateTimeArr = dateTimeString.split("_");
	            return dateTimeArr;
	        }else {
	        	try {
	        		throw new Exception("Issue in getting business date via pattern template");
	        	}catch(Exception ex) {
	        		log.error(ex.getMessage());
	        		return dateTimeArr;
	        	}
	        	
	        }
	      
		}
	}
	
	private boolean isValidEtfLine(String[] nextline, Iterable<ETFClassification> etfClassifications) {

		boolean validEtfLine = false;

		Iterator<ETFClassification> etfClassIter = etfClassifications.iterator();

		while (etfClassIter.hasNext()) {
			ETFClassification etfClassFn = etfClassIter.next();

			for (String line : nextline) {

				if (line.startsWith(ETF_LOOKUP_STARTCODE + etfClassFn.getEtfId().trim())) {
					validEtfLine = true;
				}
			}
		}

		return validEtfLine;
	}

	private String getTheJSONStringETF(Integer templateId, List<TemplateFields> templateFieldFields,
			String[] nextLine) {

		JSONObject obj = new JSONObject();
		try {
			// By default add the templateId, eventId and taskId in JSON to every message to
			// be used at consumer part.
			obj.put(DataPublisherConstants.JSON_TEMPLATE_ID, String.valueOf(templateId));
			int counter = 0;
			for (String dataString : nextLine) {
				// below condition was added to handle RPrice files which is having different
				// columns compare to other files.
				if (dataString.startsWith(ETF_LOOKUP_STARTCODE)) {

					if (templateFieldFields.get(counter).getFieldseq() == 0) {
						log.info("This column {} from file has to skip and it should not be part of JSON ",
								templateFieldFields.get(counter).getFieldname());
						counter++;
						continue;
					}

				
					obj.put(templateFieldFields.get(counter).getFieldname(), dataString);

					obj.put(templateFieldFields.get(0).getFieldname(), dataString.substring(2, 11));
					obj.put(templateFieldFields.get(1).getFieldname(), dataString.substring(40, 42));

					Integer securityIdType = Integer.valueOf(dataString.substring(40, 42));

					if (securityIdType != null) {
						obj.put(templateFieldFields.get(2).getFieldname(),
								dataString.substring(42, getSecIdLastIndex(securityIdType)));
					}

					obj.put(ATTRIBUTE_ETF_SOURCETYPE, ETF_FILE_SOURCE);
					obj.put(ATTRIBUTE_ETF_ASSETCLASSTYPE, ETF_ASSETCLASSTYPE);

					counter++;

				}
			}
		} catch (JSONException e) {
			log.error("Exception while generationg JSON String ");
			e.printStackTrace();
		}

		return obj.toString();
	}

	private Integer getSecIdLastIndex(Integer securityTdType) {

		Integer lastIndex = null;

		if (securityTdType != null) {

			switch (securityTdType) {
			case 01:
				lastIndex = 51;
				break;
			case 02:
				lastIndex = 49;
				break;
			case 03:
				lastIndex = 54;
				break;
			case 04:
				lastIndex = 54;
				break;
			}

		}
		return lastIndex;
	}
	

}
