package com.shopping.platform.orders.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaOrderReadRepository extends JpaRepository<OrderReadEntity, String> {
    List<OrderReadEntity> findByUserId(String userId);
}