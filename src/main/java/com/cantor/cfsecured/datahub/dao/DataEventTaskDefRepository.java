package com.cantor.cfsecured.datahub.dao;

import static com.cantor.cfsecured.datahub.utils.SQLUtils.GET_ALL_CSL_EVENTS;
import static com.cantor.cfsecured.datahub.utils.SQLUtils.GET_EVENT_DEF;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.cantor.cfsecured.datahub.model.DataEventTaskDef;

public interface DataEventTaskDefRepository extends CrudRepository<DataEventTaskDef, Integer> {

	@Query(nativeQuery = true, value = GET_EVENT_DEF)
	DataEventTaskDef findByEventTemplateId(int templateId);

	@Query(nativeQuery = true, value = GET_ALL_CSL_EVENTS)
	List<DataEventTaskDef> findByCslEvents();

}
