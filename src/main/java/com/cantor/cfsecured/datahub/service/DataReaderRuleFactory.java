package com.cantor.cfsecured.datahub.service;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.scheduler.FileReaderScheduler;
import com.cantor.cfsecured.datahub.scheduler.JsonFileReader;


@Component
public class DataReaderRuleFactory implements ApplicationContextAware {

	@Autowired
	private ApplicationContext applicationContext;
	
	@Autowired
	@Qualifier("fileReaderScheduler")
	private IDataReader fileReaderScheduler;
	
	@Autowired
	@Qualifier("xmlFileReader")
	private IDataReader xmlFileReader;
	
	@Autowired
	@Qualifier("dataBaseReader")
	private IDataReader dataBaseReader;
	
	@Autowired
	@Qualifier("jsonFileReader")
	private IDataReader jsonFileReader;
	
	@Override
	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		this.applicationContext = applicationContext;
	}
	
	public ApplicationContext getContext() {
        return applicationContext;
    }
	
	public IDataReader getDataProcessingClass(String nType) {
		if("TXT".equals(nType) || "CSV".equals(nType)) {
			fileReaderScheduler = (FileReaderScheduler)applicationContext.getBean("fileReaderScheduler");
			return fileReaderScheduler;
		} else if("XML".equals(nType)) {
			xmlFileReader = (XmlFileReader)applicationContext.getBean("xmlFileReader");
			return xmlFileReader;
		} else if("JSON".equals(nType)) {
			jsonFileReader = (JsonFileReader)applicationContext.getBean("jsonFileReader");
			return jsonFileReader;
		}else if("".equals(nType)) {
			dataBaseReader = (DataBaseReader)applicationContext.getBean("dataBaseReader");
			return dataBaseReader;
		}
		
		return null;
	}

	public CslHandler getCslJobHandler(String jobId) {	
		return (CslHandler)applicationContext.getBean(jobId);
	}
	
	public PostProcessor getPostProcessor(String name) {	
		return (PostProcessor)applicationContext.getBean(name);
	}
}

