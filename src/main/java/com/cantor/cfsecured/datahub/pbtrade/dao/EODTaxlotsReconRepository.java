package com.cantor.cfsecured.datahub.pbtrade.dao;


import java.sql.Date;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlotsRecon;

@Repository
public interface EODTaxlotsReconRepository extends CrudRepository<EodTaxlotsRecon, Integer>
{

	@Query(nativeQuery=true, value="{CALL GetEODTaxlotReconSummary(:businessdt)}")
	Iterable<EodTaxlotsRecon> getTaxlotRecondiff(@Param("businessdt")Date businessdt);

}
