package com.shopping.platform.orders.adapters.out.persistence;

import com.shopping.platform.orders.application.port.out.OrderRepository;
import com.shopping.platform.orders.domain.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaOrderRepository implements OrderRepository {

    private final SpringDataOrderRepository repository;

    @Override
    public Order save(Order order) {
        return repository.save(OrderEntity.fromDomain(order)).toDomain();
    }

    @Override
    public Optional<Order> findById(String id) {
        return repository.findById(UUID.fromString(id))
                .map(OrderEntity::toDomain);
    }
}
