package com.shopping.platform.orders.application.port.out;

import com.shopping.platform.orders.domain.model.Order;

import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(String id);
}