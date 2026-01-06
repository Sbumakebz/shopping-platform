package com.shopping.platform.category.domain.ports.out;

import com.shopping.platform.category.domain.model.Category;

import java.util.List;

public interface CategoryRepository {
    List<Category> findAll();
    Category findById(String id);
    List<Category> findByParentId(String parentId);
}