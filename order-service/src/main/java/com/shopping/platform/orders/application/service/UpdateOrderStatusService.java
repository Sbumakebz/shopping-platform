package com.shopping.platform.orders.application.service;

import com.shopping.platform.orders.application.port.in.OrderStatusUpdateCommand;
import com.shopping.platform.orders.application.port.in.UpdateOrderStatusUseCase;
import com.shopping.platform.orders.application.port.out.OrderRepository;
import com.shopping.platform.orders.domain.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateOrderStatusService implements UpdateOrderStatusUseCase {

    private final OrderRepository repository;

    @Override
    public void update(String orderId, OrderStatusUpdateCommand command) {

        Order order = repository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        switch (command.getStatus()) {
            case INVENTORY_RESERVED -> order.markInventoryReserved();
            case INVENTORY_FAILED -> order.markInventoryFailed();
            case CANCELLED -> order.cancel();
            case COMPLETED -> order.complete();
        }

        repository.save(order);
    }
}

