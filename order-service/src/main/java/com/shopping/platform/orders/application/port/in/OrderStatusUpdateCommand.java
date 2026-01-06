package com.shopping.platform.orders.application.port.in;

import com.shopping.platform.orders.domain.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OrderStatusUpdateCommand {
    private OrderStatus status;
}
