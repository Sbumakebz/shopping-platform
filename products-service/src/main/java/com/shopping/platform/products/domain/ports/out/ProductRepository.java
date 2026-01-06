package com.shopping.platform.products.domain.ports.out;

import com.shopping.platform.products.domain.model.Product;

import java.util.List;

public interface ProductRepository {
    List<Product> findAll();
    List<Product> findByCategory(String categoryId);
    Product findById(String id);
}