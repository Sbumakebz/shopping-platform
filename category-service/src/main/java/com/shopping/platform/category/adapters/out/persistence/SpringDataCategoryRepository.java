package com.shopping.platform.category.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SpringDataCategoryRepository
        extends JpaRepository<CategoryEntity, String> {
    List<CategoryEntity> findByParentId(String parentId);
}
