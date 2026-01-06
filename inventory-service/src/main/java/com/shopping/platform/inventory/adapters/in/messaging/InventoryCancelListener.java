package com.shopping.platform.inventory.adapters.in.messaging;

import com.shopping.platform.events.OrderCancelledEvent;
import com.shopping.platform.inventory.application.port.in.CancelInventoryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryCancelListener {

    private final CancelInventoryUseCase cancel;

    @KafkaListener(topics = "order-cancelled", groupId = "inventory")
    public void onCancel(OrderCancelledEvent event) {
        event.items().forEach(item ->
                cancel.cancel(event.orderId(), item.getProductId(), item.getQuantity()));
    }
}
