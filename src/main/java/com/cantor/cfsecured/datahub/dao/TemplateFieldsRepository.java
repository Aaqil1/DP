package com.cantor.cfsecured.datahub.dao;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.model.TemplateFields;

@Repository
public interface TemplateFieldsRepository extends CrudRepository<TemplateFields, Integer> {

	@Query(nativeQuery=true, value="SELECT * FROM CPS_ODS.dbo.TemplateFields templateFields with (nolock) WHERE templateFields.templateId = ?1 ORDER BY templateFields.fieldId ASC")
	List<TemplateFields> findByTemplateid(Integer templateId);
}
