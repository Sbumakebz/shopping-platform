package com.shopping.platform.orders.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class OrderItem {

    private final String productId;
    private final String name;
    private final int quantity;
    private final BigDecimal price;

    public BigDecimal total() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
