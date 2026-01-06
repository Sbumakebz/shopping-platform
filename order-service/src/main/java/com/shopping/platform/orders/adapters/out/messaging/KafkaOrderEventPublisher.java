package com.shopping.platform.orders.adapters.out.messaging;

import com.shopping.platform.events.OrderCreatedEvent;
import com.shopping.platform.orders.application.port.out.OrderEventPublisher;
import com.shopping.platform.orders.domain.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafka;

    @Override
    public void publishOrderCreated(Order order) {

        kafka.send("order-created", new OrderCreatedEvent(
                order.getId(),
                order.getUserId(),
                order.getItems()
        ));
    }
}
