package com.shopping.platform.orders.application.port.in;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class OrderItemCommand {
    private String productId;
    private String name;
    private int quantity;
    private BigDecimal price;

    public BigDecimal total() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}