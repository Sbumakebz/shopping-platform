package com.shopping.platform.orders.domain.model;

import com.github.f4b6a3.ulid.UlidCreator;
import com.shopping.platform.orders.application.port.in.OrderItemCommand;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
public class Order {

    private final String id;
    private final String userId;
    private final List<OrderItem> items;
    private OrderStatus status;

    public Order(String id, String userId, List<OrderItem> items) {
        this.id = id;
        this.userId = userId;
        this.items = List.copyOf(items);
        this.status = OrderStatus.CREATED;
    }

    public static Order create(String userId, List<OrderItemCommand> commands) {

        if (commands == null || commands.isEmpty())
            throw new IllegalArgumentException("Order must contain at least one item");

        List<OrderItem> items = commands.stream()
                .map(command -> new OrderItem(command.getProductId(), command.getName(), command.getQuantity(), command.getPrice()))
                .toList();

        return new Order(
                "ORD-" + UlidCreator.getUlid().toString(),
                userId,
                items
        );
    }

    public BigDecimal totalAmount() {
        return items.stream()
                .map(OrderItem::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void markInventoryReserved() {
        if (status != OrderStatus.CREATED)
            throw new IllegalStateException("Invalid state");
        this.status = OrderStatus.INVENTORY_RESERVED;
    }

    public void markInventoryFailed() {
        this.status = OrderStatus.INVENTORY_FAILED;
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
    }

    public void complete() {
        this.status = OrderStatus.COMPLETED;
    }
}
