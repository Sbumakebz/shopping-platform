package com.shopping.platform.orders.adapters.in.messaging;

import com.shopping.platform.orders.application.port.in.OrderStatusUpdateCommand;
import com.shopping.platform.orders.application.port.in.UpdateOrderStatusUseCase;
import com.shopping.platform.orders.domain.model.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryFailedListener {

    private final UpdateOrderStatusUseCase updater;

    @KafkaListener(topics = "inventory-failed")
    public void onFailed(String orderId) {
        updater.update(orderId, new OrderStatusUpdateCommand(OrderStatus.INVENTORY_FAILED));
    }
}

