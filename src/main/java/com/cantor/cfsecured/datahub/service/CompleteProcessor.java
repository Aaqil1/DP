package com.cantor.cfsecured.datahub.service;

import java.io.File;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.utils.DateUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CompleteProcessor implements PostProcessor{

	@Value("${done.file.path}")
	private String workDir;
	
	@Override
	public void postProcessDataEvent(DataEvent event, DataTemplate template) {
		
		try {
	
			String fileName = template.getTemplateName() + "_"
					+ (event.getParams() != null && event.getParams().contains(Constants.ENTITY_CFE) ? Constants.CFE + "_" : "")
					+ DateUtils.getFormattedDateString(event.getBusinessDate(), DateUtils.YYYY_MM_DD)
					+ Constants.DONE_EXT;
			
			log.info(" creating {} file at folder {}", fileName,workDir );
		
			File file = new File (workDir+ fileName);
			
			boolean isFileCreated = file.createNewFile();
			
			log.info( "is {} file created ? {}", file.getName(), isFileCreated);
				
		}catch (Exception e) {
			log.error(" Error in post process  {}", e.getMessage());
			e.printStackTrace();
		}
	}

}
