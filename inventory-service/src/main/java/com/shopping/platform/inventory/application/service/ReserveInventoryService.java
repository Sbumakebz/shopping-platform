package com.shopping.platform.inventory.application.service;

import com.shopping.platform.inventory.application.port.in.ReserveInventoryUseCase;
import com.shopping.platform.inventory.application.port.out.InventoryEventPublisher;
import com.shopping.platform.inventory.application.port.out.InventoryRepository;
import com.shopping.platform.inventory.domain.exception.ProductNotFoundException;
import com.shopping.platform.inventory.domain.model.InventoryItem;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReserveInventoryService implements ReserveInventoryUseCase {

    private final InventoryRepository repo;
    private final InventoryEventPublisher publisher;
    private final CircuitBreaker inventoryBreaker;

    @Override
    public void reserve(UUID orderId, String productId, int qty) {
        // Use decorateRunnable since you aren't returning a value
        Runnable guarded = CircuitBreaker.decorateRunnable(inventoryBreaker, () ->
                doReserve(orderId, productId, qty)
        );

        Try.run(guarded::run)
                .onSuccess(v -> publisher.publishReserved(orderId, productId, qty))
                .onFailure(ex -> publisher.publishFailed(orderId, productId));
    }

    private void doReserve(UUID orderId, String productId, int qty) {
        InventoryItem item = repo.findByProductId(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        // This will now throw InsufficientStockException if logic fails
        item.reserve(qty);

        // Only saves if reservation was successful
        repo.save(item);
    }

    void fail(UUID orderId, String productId, int qty, Throwable t) {
        publisher.publishFailed(orderId, productId);
    }
}

