package com.shopping.platform.inventory.application.port.in;

import java.util.UUID;

public interface ReserveInventoryUseCase {
    void reserve(UUID orderId, String productId, int qty);
}
