package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.ProductRepository;
import com.cantor.cfsecured.datahub.model.persistent.OCCPriceProduct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@CacheConfig(cacheNames = DataPublisherConstants.CACHE_PRODUCTS)
@Slf4j
public class ProductService implements HasInternalCache {

    @Value("${product.cache.reset.time}")
    private String resetTime;
    @Getter
    private ZonedDateTime cacheDate;
    private ProductRepository productRepository;
    private Map<String, OCCPriceProduct> products;
    private CacheManager cacheManager;

    @Autowired
    public ProductService(ProductRepository productRepository, CacheManager cacheManager) {
        this.productRepository = productRepository;
        this.cacheManager = cacheManager;
    }

    @PostConstruct
    public void init() {
        log.info(" Fetching all products as part of init ...");
        products = getListedDerivativesProducts();
        cacheManager.getCache(DataPublisherConstants.CACHE_PRODUCTS).put(DataPublisherConstants.CACHE_PRODUCTS, products);
    }

    @Cacheable
    public Map<String, OCCPriceProduct> getListedDerivativesProducts() {
        products = new HashMap<>();
        try {
            List<OCCPriceProduct> occPriceProducts = productRepository.getProductsForListedDerivatives();
            occPriceProducts.forEach(pdt -> products.put(pdt.getSymbol(), pdt));
            cacheDate = ZonedDateTime.now();
            log.info("products size--------> {}", products.size());
        } catch (Exception e) {
            log.error("Exception occurred when fetching products with type Listed Derivatives {}", e);
        }
        return products;
    }

    @Override
    public void clearCache() {
        products = null;
    }


    public void reloadProducts() {
        // reload whole dataset here
        products = getListedDerivativesProducts();
        cacheManager.getCacheNames().stream().forEach(cacheName -> {
            String cacheKey = cacheManager.getCache(cacheName).getName();
            if (cacheKey.equals(DataPublisherConstants.CACHE_PRODUCTS)) {
                cacheManager.getCache(cacheKey).put(cacheKey, products);
            }
        });
    }

    @Override
    public void refreshCache() {
        log.info("Product Cache - refreshCache called!");
        reloadProducts();
    }

    public synchronized Long getProductIdByKey(String productKey) {
        Long productId = null;
        try {
            ZonedDateTime currentTime = ZonedDateTime.now();
            if (getCacheDate() == null || getCacheDate().plusHours(Integer.parseInt(resetTime)).isBefore(currentTime)) {
                log.info("Fetch latest OCC Products into OCC Product Cache.");
                products = getListedDerivativesProducts();
                cacheManager.getCache("products").put("products", products);
            }
            if (products != null && !products.isEmpty()) {
                OCCPriceProduct matchingOCCPriceProduct = products.get(productKey);
                if (matchingOCCPriceProduct != null) {
                    productId = matchingOCCPriceProduct.getProductID();
                }
            }
        } catch (Exception e) {
            log.error("Exception occurred when fetching product by key: ", e);
        }
        return productId;
    }


}
