package com.cantor.cfsecured.datahub.service;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.DataTemplate;

import lombok.NonNull;

@Service
public interface DataTemplateService {

	Map<String, DataTemplate> getDataTemplateMap();
	
	Iterable<DataTemplate> getAllDataTemplates();
	
	DataTemplate getDataTemplateById(int templateId);
	
	Iterable<DataTemplate> getTemplatesBySourcePath(String sourcePath);
	
	DataTemplate findDataTemplateByName(@NonNull String templateName);
}
