package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.dao.ProductRepository;
import com.cantor.cfsecured.datahub.model.persistent.OCCPriceProduct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Scope("prototype")
@Slf4j
public class OCCPricePreprocessor {

    private Map<String, OCCPriceProduct> products;

    @Autowired
    ProductRepository productRepository;

    public OCCPricePreprocessor(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @PostConstruct
    public void init() {
        log.info(" Fetching all products as part of init ...");
        products = loadListedDerivativesProducts();
    }

    public Long getProductIdByKey(String productKey) {
        Long productId = null;
        try {
            if (products != null && !products.isEmpty()) {
                OCCPriceProduct matchingOCCPriceProduct = products.get(productKey);
                if (matchingOCCPriceProduct != null) {
                    productId = matchingOCCPriceProduct.getProductID();
                }
            }
        } catch (Exception e) {
            log.error("Exception occurred when fetching product by key: ", e.getMessage());
        }
        return productId;
    }

    private Map<String, OCCPriceProduct> loadListedDerivativesProducts() {
        products = new HashMap<>();
        List<OCCPriceProduct> OCCPriceProductList = productRepository.getProductsForListedDerivatives();
        OCCPriceProductList.forEach(pdt -> products.put(pdt.getSymbol(), pdt));
        return products;
    }

}
