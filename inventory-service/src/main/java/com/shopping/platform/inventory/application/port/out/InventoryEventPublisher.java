package com.shopping.platform.inventory.application.port.out;

import java.util.UUID;

public interface InventoryEventPublisher {

    void publishReserved(UUID orderId, String productId, int qty);

    void publishFailed(UUID orderId, String productId);

    void publishCancelled(UUID orderId, String productId);
}
