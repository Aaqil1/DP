package com.cantor.cfsecured.datahub.dao;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.utils.SQLUtils;

public interface DataEventDependencyRepository extends CrudRepository<DataEventDependency, Integer> {
	
	@Query(nativeQuery=true, value= SQLUtils.GET_EVENT_DEPENDENCY_BY_EVENT)
	DataEventDependency findByEventId(int eventId);

	@Query(nativeQuery=true, value= SQLUtils.GET_EVENT_DEPENDENCY_BY_DEPENDENTS)
	List<DataEventDependency> findByDependentEventId(Integer dependentEventId);
}
