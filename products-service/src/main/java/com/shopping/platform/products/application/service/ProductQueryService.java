package com.shopping.platform.products.application.service;

import com.shopping.platform.products.domain.model.Product;
import com.shopping.platform.products.domain.ports.out.ProductRepository;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@CacheConfig(cacheNames = "products")
public class ProductQueryService {

    private final ProductRepository repo;

    public ProductQueryService(ProductRepository repo) {
        this.repo = repo;
    }

    // Uses a fixed key "all" since this method has no arguments
    @Cacheable(key = "'all'")
    public List<Product> all() {
        return repo.findAll();
    }

    // Uses the categoryId as the unique key in the cache
    @Cacheable(key = "#categoryId")
    public List<Product> byCategory(String categoryId) {
        return repo.findByCategory(categoryId);
    }

    // Uses the product id as the unique key
    @Cacheable(key = "#id")
    public Product byId(String id) {
        return repo.findById(id);
    }
}
