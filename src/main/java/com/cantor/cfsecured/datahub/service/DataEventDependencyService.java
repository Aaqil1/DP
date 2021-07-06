package com.cantor.cfsecured.datahub.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.DataEventDependency;

@Service
public interface DataEventDependencyService {
	
	DataEventDependency createDataEventDependency(Integer eventId, Integer dependentId);
	
	DataEventDependency getDataEventDependency(Integer eventId);
	
	List<DataEventDependency> getDataEventsByDependent(Integer eventId);
}
