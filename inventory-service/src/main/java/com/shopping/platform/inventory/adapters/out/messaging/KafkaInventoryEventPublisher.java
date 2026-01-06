package com.shopping.platform.inventory.adapters.out.messaging;

import com.shopping.platform.events.InventoryCancelledEvent;
import com.shopping.platform.events.InventoryFailedEvent;
import com.shopping.platform.events.InventoryReservedEvent;
import com.shopping.platform.inventory.application.port.out.InventoryEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class KafkaInventoryEventPublisher implements InventoryEventPublisher {

    private final KafkaTemplate<UUID, Object> kafka;

    public static final String RESERVED_TOPIC = "inventory-reserved";
    public static final String FAILED_TOPIC   = "inventory-failed";
    public static final String CANCEL_TOPIC   = "inventory-cancelled";

    @Override
    public void publishReserved(UUID orderId, String productId, int qty) {
        kafka.send(RESERVED_TOPIC, orderId,
                new InventoryReservedEvent(orderId, productId, qty, Instant.now()));
    }

    @Override
    public void publishFailed(UUID orderId, String productId) {
        kafka.send(FAILED_TOPIC, orderId,
                new InventoryFailedEvent(orderId, productId, "INSUFFICIENT_STOCK", Instant.now()));
    }

    @Override
    public void publishCancelled(UUID orderId, String productId) {
        kafka.send(CANCEL_TOPIC, orderId,
                new InventoryCancelledEvent(orderId, productId, Instant.now()));
    }
}
