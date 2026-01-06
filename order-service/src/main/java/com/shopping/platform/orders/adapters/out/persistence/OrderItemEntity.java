package com.shopping.platform.orders.adapters.out.persistence;

import com.shopping.platform.orders.domain.model.OrderItem;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemEntity {

    @Id
    @GeneratedValue
    private Long id;

    private String productId;
    private String name;
    private int quantity;
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    private OrderEntity order;

    public static OrderItemEntity fromDomain(OrderItem item, OrderEntity order) {
        return new OrderItemEntity(null, item.getProductId(), item.getName(), item.getQuantity(), item.getPrice(), order);
    }

    public OrderItem toDomain() {
        return new OrderItem(productId, name, quantity, price);
    }
}

