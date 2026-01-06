package com.shopping.platform.orders.domain.model;

import com.shopping.platform.orders.application.port.in.OrderStatusUpdateCommand;
import com.shopping.platform.orders.application.port.out.OrderRepository;
import com.shopping.platform.orders.application.service.UpdateOrderStatusService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateOrderStatusServiceTest {

    @Mock
    OrderRepository repository;

    @InjectMocks
    UpdateOrderStatusService service;

    @Test
    void inventoryReserved_updates_status() {

        Order order = new Order(UUID.randomUUID(), "u1", List.of());
        when(repository.findById(any())).thenReturn(Optional.of(order));

        service.update(order.getId().toString(),
                new OrderStatusUpdateCommand(OrderStatus.INVENTORY_RESERVED));

        assertEquals(OrderStatus.INVENTORY_RESERVED, order.getStatus());
        verify(repository).save(order);
    }

    @Test
    void inventoryFailed_updates_status() {

        Order order = new Order(UUID.randomUUID(), "u1", List.of());
        when(repository.findById(any())).thenReturn(Optional.of(order));

        service.update(order.getId().toString(),
                new OrderStatusUpdateCommand(OrderStatus.INVENTORY_FAILED));

        assertEquals(OrderStatus.INVENTORY_FAILED, order.getStatus());
    }
}

