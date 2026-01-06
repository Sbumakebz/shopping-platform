package com.shopping.platform.orders.application.port.in;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;

import java.util.List;

@Getter
public class CreateOrderCommand {

    @NotBlank
    private final String userId;

    @NotEmpty
    private final List<OrderItemCommand> items;

    public CreateOrderCommand(String userId, List<OrderItemCommand> items) {
        this.userId = userId;
        this.items = items;
    }
}

