package com.shopping.platform.orders.application.service;

import com.github.f4b6a3.ulid.UlidCreator;
import com.shopping.platform.orders.application.port.in.CreateOrderCommand;
import com.shopping.platform.orders.application.port.in.CreateOrderUseCase;
import com.shopping.platform.orders.application.port.in.OrderItemCommand;
import com.shopping.platform.orders.application.port.out.OrderEventPublisher;
import com.shopping.platform.orders.application.port.out.OrderRepository;
import com.shopping.platform.orders.domain.model.Order;
import com.shopping.platform.orders.domain.model.OrderItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class CreateOrderService implements CreateOrderUseCase {

    private final OrderRepository repository;
    private final OrderEventPublisher publisher;

    private final Map<String, String> idempotencyCache = new ConcurrentHashMap<>();

    @Override
    public String create(CreateOrderCommand command) {

        Order order = new Order(
                "ORD-" + UlidCreator.getUlid().toString(),
                command.getUserId(),
                command.getItems().stream()
                        .map(i -> new OrderItem(i.getProductId(), i.getName(), i.getQuantity(), i.getPrice()))
                        .toList()
        );

        repository.save(order);
        publisher.publishOrderCreated(order);

        return order.getId().toString();
    }

    @Override
    public String createIdempotent(String key, String userId, List<OrderItemCommand> items) {

        return idempotencyCache.computeIfAbsent(key,
                k -> createInternal(k, userId, items));
    }

    private String createInternal(String key, String userId, List<OrderItemCommand> items) {

        Order order = Order.create(userId, items);
        repository.save(order);
        publisher.publishOrderCreated(order);
        return order.getId().toString();
    }
}

