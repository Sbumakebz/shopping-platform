package com.shopping.platform.events;

import com.shopping.platform.orders.domain.model.OrderItem;

import java.util.List;
import java.util.UUID;

public record OrderCancelledEvent(
        UUID orderId,
        String reason,
        List<OrderItem> items
) { }