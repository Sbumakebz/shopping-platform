package com.shopping.platform.inventory;

import com.shopping.platform.inventory.domain.exception.InsufficientStockException;
import com.shopping.platform.inventory.domain.model.InventoryItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryItemTest {

    @Test
    void shouldReserveStockSuccessfully() {
        InventoryItem item = new InventoryItem("PROD-1", 10, 0);

        item.reserve(3);

        assertEquals(7, item.getAvailable());
        assertEquals(3, item.getReserved());
    }

    @Test
    void shouldThrowExceptionWhenStockIsInsufficient() {
        InventoryItem item = new InventoryItem("PROD-1", 2, 0);

        assertThrows(InsufficientStockException.class, () -> item.reserve(5));
    }

    @Test
    void shouldCancelAndRestoreStock() {
        InventoryItem item = new InventoryItem("PROD-1", 5, 5);

        item.cancel(3);

        assertEquals(8, item.getAvailable());
        assertEquals(2, item.getReserved());
    }
}