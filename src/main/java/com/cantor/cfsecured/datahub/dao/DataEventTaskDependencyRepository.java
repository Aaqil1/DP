package com.cantor.cfsecured.datahub.dao;

import static com.cantor.cfsecured.datahub.utils.SQLUtils.GET_DEPENDENCY_TASK;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.cantor.cfsecured.datahub.model.DataEventTaskDependency;

public interface DataEventTaskDependencyRepository extends CrudRepository<DataEventTaskDependency, Integer> {

	@Query(nativeQuery=true, value= GET_DEPENDENCY_TASK)
	DataEventTaskDependency findByTaskId(int taskId);
	
}