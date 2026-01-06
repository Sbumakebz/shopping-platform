package com.shopping.platform.inventory.application.service;

import com.shopping.platform.inventory.application.port.in.CancelInventoryUseCase;
import com.shopping.platform.inventory.application.port.out.InventoryEventPublisher;
import com.shopping.platform.inventory.application.port.out.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CancelInventoryService implements CancelInventoryUseCase {

    private final InventoryRepository repo;
    private final InventoryEventPublisher publisher;

    @Override
    @Transactional // Ensures atomicity: DB save and Event publishing
    public void cancel(UUID orderId, String productId, int qty) {

        repo.findByProductId(productId).ifPresent(item -> {
            // 1. Perform domain logic (restores available stock)
            item.cancel(qty);

            // 2. Persist the updated state
            repo.save(item);

            // 3. Notify the system that stock has been released
            publisher.publishCancelled(orderId, productId);
        });
    }
}