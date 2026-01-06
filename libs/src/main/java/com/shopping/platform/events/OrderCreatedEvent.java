package com.shopping.platform.events;

import com.shopping.platform.orders.domain.model.OrderItem;

import java.util.List;
import java.util.UUID;

/**
 * Represents an event triggered when a new order is placed.
 * Records are immutable and provide built-in getters, equals, and hashCode.
 */
public record OrderCreatedEvent(
        UUID orderId,
        String userId,
        List<OrderItem> items
) {
}