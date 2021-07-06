package com.cantor.cfsecured.datahub.service;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataTemplate;

import lombok.NonNull;

@Component
public class DataTemplateServiceImpl implements DataTemplateService {

	private static Map<String, DataTemplate> dataTemplateMap = null;
	
	@Autowired
	private DataTemplateRepository dataTemplateRepository;
	
	@Override
	public Iterable<DataTemplate> getAllDataTemplates() {
		Iterable<DataTemplate> dataTemplates = dataTemplateRepository.findAll();
		return dataTemplates;
	}
	
	@Override
	public DataTemplate getDataTemplateById(int templateId) {
		Optional<DataTemplate> dataTemplateContainer = dataTemplateRepository.findById(templateId);
		if(dataTemplateContainer.isPresent()) {
			return dataTemplateContainer.get();
		} else {
			return null;	
		}
	}

	@Override
	public Map<String, DataTemplate> getDataTemplateMap() {
		if(dataTemplateMap == null) {
			dataTemplateMap = new HashMap<>();
		}
		
		Iterable<DataTemplate> dataTemplates = dataTemplateRepository.findAll();
		Iterator<DataTemplate> itr = dataTemplates.iterator();
		while(itr.hasNext()) {
			DataTemplate dataTemplateObj = itr.next();
			dataTemplateMap.put(dataTemplateObj.getSourceName(), dataTemplateObj);
			
		}
		
		return dataTemplateMap;
	}

	@Override
	public Iterable<DataTemplate> getTemplatesBySourcePath(String sourcePath) {
		Iterable<DataTemplate> dataTemplates = dataTemplateRepository.findBySourcePath(sourcePath);
		return dataTemplates;
	}
	
	@Override
	public DataTemplate findDataTemplateByName(@NonNull String templateName) {
		return this.dataTemplateRepository.findFirstByTemplateName(templateName);
	}

}
