package com.cantor.cfsecured.datahub.dao;


import com.cantor.cfsecured.datahub.model.persistent.PrimeOCCPricesPK;
import com.cantor.cfsecured.datahub.model.persistent.PrimeOCCPricesStg;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrimeOCCPriceRepository extends CrudRepository<PrimeOCCPricesStg, PrimeOCCPricesPK> {

}