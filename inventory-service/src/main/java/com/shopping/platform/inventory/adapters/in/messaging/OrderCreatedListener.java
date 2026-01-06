package com.shopping.platform.inventory.adapters.in.messaging;

import com.shopping.platform.events.OrderCreatedEvent;
import com.shopping.platform.inventory.application.port.in.ReserveInventoryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderCreatedListener {

    private final ReserveInventoryUseCase reserve;

    @KafkaListener(topics = "order-created", groupId = "inventory")
    public void onOrderCreated(OrderCreatedEvent event) {
        event.items().forEach(i ->
                reserve.reserve(event.orderId(), i.getProductId(), i.getQuantity()));
    }
}
