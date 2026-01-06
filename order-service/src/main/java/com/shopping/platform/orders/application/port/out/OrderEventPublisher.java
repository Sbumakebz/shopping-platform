package com.shopping.platform.orders.application.port.out;

import com.shopping.platform.orders.domain.model.Order;

public interface OrderEventPublisher {
    void publishOrderCreated(Order order);
}
