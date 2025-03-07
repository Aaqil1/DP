package com.cantor.cfsecured.datahub.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FileUtils {
	
	
	private FileUtils() {
		
	}

	
	public static String[] getBusinessDateFromFileName(String fileName, String fileNamePrefix) {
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
	
	
	public static Path getDestinationDirPath(String sourceDir, String newFolderName) {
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
	
	
	public static void moveFile(File latestFile, Path destinationDir) {	

		log.info(" latestfiles {} will be copied to {} ", latestFile.getAbsoluteFile() , destinationDir);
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
	
	
	public static void deleteFile(File latestFile) {
		Path fileDeletionPath = Paths.get(latestFile.getAbsolutePath());
		try {
			Files.delete(fileDeletionPath);
		} catch (IOException e) {
			log.error("Exception while deleting the File {}" + latestFile.getName());
			e.printStackTrace();
		}
	}
	
	
}
