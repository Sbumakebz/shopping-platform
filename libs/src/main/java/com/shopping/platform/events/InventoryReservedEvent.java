package com.shopping.platform.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain Event representing a successful inventory reservation.
 */
public record InventoryReservedEvent(
        UUID orderId,
        String productId,
        Integer qty,
        Instant occurredAt
) { }
