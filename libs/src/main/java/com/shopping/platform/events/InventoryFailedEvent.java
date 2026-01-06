package com.shopping.platform.events;

import java.time.Instant;
import java.util.UUID;

public record InventoryFailedEvent(
        UUID orderId,
        String productId,
        String reason,
        Instant occurredAt
) { }
