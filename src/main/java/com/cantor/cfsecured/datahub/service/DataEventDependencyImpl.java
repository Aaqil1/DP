package com.cantor.cfsecured.datahub.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.dao.DataEventDependencyRepository;
import com.cantor.cfsecured.datahub.model.DataEventDependency;

@Component
public class DataEventDependencyImpl implements DataEventDependencyService {

	@Autowired
	private DataEventDependencyRepository eventDependencyRepository;

	

	@Override
	public DataEventDependency createDataEventDependency(Integer eventId, Integer dependentId) {
		
		DataEventDependency dependency = new DataEventDependency();
		dependency.setEventId(eventId);
		dependency.setDependentEventId(dependentId);
		dependency.setCreateTime( new Date(System.currentTimeMillis()));
		dependency.setLastModified( new Date(System.currentTimeMillis()));
		dependency.setLastModifiedBy("System");
		
		return eventDependencyRepository.save(dependency);
	}
	
	
	@Override
	public DataEventDependency getDataEventDependency(Integer eventId) {
		
		return eventDependencyRepository.findByEventId(eventId);
	}


	@Override
	public List<DataEventDependency> getDataEventsByDependent(Integer eventId) {
		
		return eventDependencyRepository.findByDependentEventId(eventId);
	}

	
}
