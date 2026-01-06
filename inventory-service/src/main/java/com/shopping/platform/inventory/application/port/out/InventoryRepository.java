package com.shopping.platform.inventory.application.port.out;

import com.shopping.platform.inventory.domain.model.InventoryItem;

import java.util.Optional;

public interface InventoryRepository {
    /**
     * Finds an item by its business identifier.
     * Returns Optional to force the caller to handle the "not found" case.
     */
    Optional<InventoryItem> findByProductId(String productId);

    /**
     * Persists the current state of the domain model.
     */
    void save(InventoryItem item);
}

