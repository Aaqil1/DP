package com.cantor.cfsecured.datahub.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.model.DataTemplate;

@Repository
public interface DataTemplateRepository extends CrudRepository<DataTemplate, Integer> {

	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataTemplates with (nolock) where sourcePath = ?1")
	Iterable<DataTemplate> findBySourcePath(String sourcePath);
	
	DataTemplate findFirstByTemplateName(String templateName);
}
