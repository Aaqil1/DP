package com.cantor.cfsecured.datahub.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.model.CSLDataSource;

@Repository
public interface CSLDataSourceRepository extends CrudRepository<CSLDataSource, Integer> {

	@Query("select ds from CSLDataSource ds where ds.sourceName = :sourceName")
	CSLDataSource findByName(@Param("sourceName") final String sourceName);
}
