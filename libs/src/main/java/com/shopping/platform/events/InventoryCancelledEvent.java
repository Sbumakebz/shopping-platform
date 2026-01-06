package com.shopping.platform.events;

import java.time.Instant;
import java.util.UUID;

public record InventoryCancelledEvent(
        UUID orderId,
        String productId,
        Instant occurredAt
) { }