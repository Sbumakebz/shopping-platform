package com.shopping.platform.category.adapters.out.persistence;

import com.shopping.platform.category.domain.model.Category;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaCategoryRepository {

    private final SpringDataCategoryRepository jpaRepo;

    public JpaCategoryRepository(SpringDataCategoryRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

    public List<Category> findAll() {
        return jpaRepo.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    public Category findById(String id) {
        return jpaRepo.findById(id)
                .map(this::toDomain)
                .orElseThrow();
    }

    public List<Category> findByParentId(String parentId) {
        return jpaRepo.findByParentId(parentId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private Category toDomain(CategoryEntity e) {
        return new Category(e.getId(), e.getName(), e.getParentId());
    }
}
