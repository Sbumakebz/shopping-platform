package com.shopping.platform.category.application.service;

import com.shopping.platform.category.domain.model.Category;
import com.shopping.platform.category.domain.ports.out.CategoryRepository;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@CacheConfig(cacheNames = "categories") // Defines a default cache name for this class
public class CategoryQueryServiceImpl implements CategoryQueryService {

    private final CategoryRepository repository;

    public CategoryQueryServiceImpl(CategoryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Cacheable(key = "'all'")
    public List<Category> findAll() {
        return repository.findAll();
    }

    @Override
    @Cacheable(key = "#id", unless = "#result == null")
    public Category findById(String id) {
        return repository.findById(id);
    }

    @Override
    @Cacheable(key = "'parent:' + #parentId")
    public List<Category> findByParentId(String parentId) {
        return repository.findByParentId(parentId);
    }
}