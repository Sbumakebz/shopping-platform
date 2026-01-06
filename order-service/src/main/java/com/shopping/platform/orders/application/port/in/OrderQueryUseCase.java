package com.shopping.platform.orders.application.port.in;

import com.shopping.platform.orders.domain.model.Order;

import java.util.List;

public interface OrderQueryUseCase {

    Order findById(String id);

    List<Order> findByUser(String userId);
}
