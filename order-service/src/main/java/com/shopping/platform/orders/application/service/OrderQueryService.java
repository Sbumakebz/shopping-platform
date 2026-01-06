package com.shopping.platform.orders.application.service;

import com.shopping.platform.orders.application.port.in.OrderQueryUseCase;
import com.shopping.platform.orders.application.port.out.OrderQueryRepository;
import com.shopping.platform.orders.domain.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderQueryService implements OrderQueryUseCase {

    private final OrderQueryRepository repository;

    @Override
    public Order findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    @Override
    public List<Order> findByUser(String userId) {
        return repository.findByUserId(userId);
    }
}
