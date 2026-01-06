package com.shopping.platform.orders.application.port.out;

import com.shopping.platform.orders.domain.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderQueryRepository {

    Optional<Order> findById(String id);

    List<Order> findByUserId(String userId);
}
