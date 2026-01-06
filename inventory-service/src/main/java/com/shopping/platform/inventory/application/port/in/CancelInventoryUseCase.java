package com.shopping.platform.inventory.application.port.in;

import java.util.UUID;

public interface CancelInventoryUseCase {
    void cancel(UUID orderId, String productId, int qty);
}
