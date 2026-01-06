package com.shopping.platform.orders.adapters.out.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopping.platform.orders.application.port.out.OrderQueryRepository;
import com.shopping.platform.orders.domain.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderQueryRepositoryImpl implements OrderQueryRepository {

    private final RedisOrderReadRepository redis;
    private final JpaOrderReadRepository jpa;
    private final ObjectMapper mapper;

    @Override
    public Optional<Order> findById(String id) {

        return redis.findById(id)
                .or(() -> jpa.findById(id))
                .map(this::toDomain)
                .map(order -> {
                    redis.save(fromDomain(order));  // warm cache
                    return order;
                });
    }

    @Override
    public List<Order> findByUserId(String userId) {
        return jpa.findByUserId(userId).stream()
                .map(this::toDomain)
                .toList();
    }

    private Order toDomain(OrderReadEntity e) {
        try {
            return mapper.readValue(e.getItemsJson(), Order.class);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private OrderReadEntity fromDomain(Order o) {
        try {
            return new OrderReadEntity(
                    o.getId().toString(),
                    o.getUserId(),
                    o.getStatus().name(),
                    mapper.writeValueAsString(o)
            );
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
