package com.cantor.cfsecured.datahub.service;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.scheduler.FileReaderScheduler;


@Component
public class DataReaderRuleFactory implements ApplicationContextAware {

	@Autowired
	private ApplicationContext applicationContext;
	
	@Autowired
	@Qualifier("fileReaderScheduler")
	private IDataReader fileReaderScheduler;
	
	@Autowired
	@Qualifier("fixXmlReader")
	private IDataReader fixXmlReader;
	
	@Autowired
	@Qualifier("dataBaseReader")
	private IDataReader dataBaseReader;
	
	@Autowired
	@Qualifier("restTemplateReader")
	private IDataReader restTemplateReader;
	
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
			fixXmlReader = (FixXmlReader)applicationContext.getBean("fixXmlReader");
			return fixXmlReader;
		} else if("".equals(nType)) {
			dataBaseReader = (DataBaseReader)applicationContext.getBean("dataBaseReader");
			return dataBaseReader;
		}
		else if("REST".equals(nType)) {
			restTemplateReader = (DataBaseReader)applicationContext.getBean("restTemplateReader");
			return restTemplateReader;
		}
		return null;
	}

	public CslHandler getCslJobHandler(String jobId) {	
		return (CslHandler)applicationContext.getBean(jobId);
	}
	
	public RestHandler getRestHandler(String jobId) {	
		return (RestHandler)applicationContext.getBean(jobId);
	}
}
