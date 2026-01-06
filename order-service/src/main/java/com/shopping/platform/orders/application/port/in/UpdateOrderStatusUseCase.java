package com.shopping.platform.orders.application.port.in;

public interface UpdateOrderStatusUseCase {
    void update(String orderId, OrderStatusUpdateCommand command);
}
