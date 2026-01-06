package com.shopping.platform.orders.domain.model;

import com.shopping.platform.orders.application.port.in.CreateOrderCommand;
import com.shopping.platform.orders.application.port.in.OrderItemCommand;
import com.shopping.platform.orders.application.port.out.OrderEventPublisher;
import com.shopping.platform.orders.application.port.out.OrderRepository;
import com.shopping.platform.orders.application.service.CreateOrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CreateOrderServiceTest {

    @Mock
    OrderRepository repository;

    @Mock
    OrderEventPublisher publisher;

    @InjectMocks
    CreateOrderService service;

    @Test
    void createOrder_persists_and_publishes_event() {
        CreateOrderCommand command = new CreateOrderCommand(
                "user-123",
                List.of(new OrderItemCommand("p1", "Laptop", 2, BigDecimal.valueOf(1000)))
        );

        String id = service.create(command);

        assertNotNull(id);
        verify(repository).save(any(Order.class));
        verify(publisher).publishOrderCreated(any(Order.class));
    }
}

