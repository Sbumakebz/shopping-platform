package com.shopping.platform.orders.adapters.out.persistence;

import com.shopping.platform.orders.domain.model.Order;
import com.shopping.platform.orders.domain.model.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderEntity {

    @Id
    private String id;

    private String userId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> items;

    public static OrderEntity fromDomain(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.id = order.getId();
        entity.userId = order.getUserId();
        entity.status = order.getStatus();
        entity.items = order.getItems().stream()
                .map(i -> OrderItemEntity.fromDomain(i, entity))
                .collect(Collectors.toList());
        return entity;
    }

    public Order toDomain() {
        return new Order(
                id,
                userId,
                items.stream().map(OrderItemEntity::toDomain).toList()
        );
    }
}
