package com.shopping.platform.orders.application.port.in.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateOrderItem(
        @NotBlank
        String productId,
        @Min(1)
        int quantity
) { }
