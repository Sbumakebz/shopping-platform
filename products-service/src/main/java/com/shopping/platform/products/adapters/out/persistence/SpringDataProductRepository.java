package com.shopping.platform.products.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SpringDataProductRepository extends JpaRepository<ProductEntity,String> {
    List<ProductEntity> findByCategoryId(String categoryId);
}
