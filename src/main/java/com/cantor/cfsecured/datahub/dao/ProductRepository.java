package com.cantor.cfsecured.datahub.dao;

import com.cantor.cfsecured.datahub.model.persistent.OCCPriceProduct;
import com.cantor.cfsecured.datahub.utils.SQLUtils;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ProductRepository extends CrudRepository<OCCPriceProduct, Long> {

    @Query(nativeQuery = true, value = SQLUtils.GET_LISTED_DERIVATIVES_PRODUCTS)
    List<OCCPriceProduct> getProductsForListedDerivatives();


}
