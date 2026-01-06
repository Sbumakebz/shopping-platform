package com.shopping.platform.products.adapters.out.persistence;

import com.shopping.platform.products.application.port.in.ProductNotFoundException;
import com.shopping.platform.products.domain.model.Product;
import com.shopping.platform.products.domain.ports.out.ProductRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaProductRepository implements ProductRepository {

    private final SpringDataProductRepository productRepository;

    public JpaProductRepository(SpringDataProductRepository repo) {
        this.productRepository = repo;
    }

    public List<Product> findAll() {
        return productRepository.findAll().stream()
                .map(e -> new Product(e.getId(), e.getName(), e.getCategoryId(), e.getPrice()))
                .toList();
    }

    public List<Product> findByCategory(String categoryId) {
        return productRepository.findByCategoryId(categoryId).stream()
                .map(e -> new Product(e.getId(), e.getName(), e.getCategoryId(), e.getPrice()))
                .toList();
    }

    public Product findById(String id) {
        return productRepository.findById(id)
                .map(entity -> new Product(entity.getId(), entity.getName(), entity.getCategoryId(), entity.getPrice()))
            .orElseThrow(() -> new ProductNotFoundException( id ));
    }
}
