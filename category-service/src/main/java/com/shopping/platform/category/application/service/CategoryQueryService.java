package com.shopping.platform.category.application.service;

import com.shopping.platform.category.domain.model.Category;

import java.util.List;

public interface CategoryQueryService {
    List<Category> findAll();
    Category findById(String id);
    List<Category> findByParentId(String parentId);
}
