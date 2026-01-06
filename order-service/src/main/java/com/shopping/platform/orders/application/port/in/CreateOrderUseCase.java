package com.shopping.platform.orders.application.port.in;

import java.util.List;

public interface CreateOrderUseCase {
    String create(CreateOrderCommand command);

    String createIdempotent(String idempotencyKey, String userId, List<OrderItemCommand> items);
}