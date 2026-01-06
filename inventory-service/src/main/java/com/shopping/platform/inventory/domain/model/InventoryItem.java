package com.shopping.platform.inventory.domain.model;

import com.shopping.platform.inventory.domain.exception.InsufficientStockException;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InventoryItem {
    private String productId;
    private int available;
    private int reserved;

    public void reserve(int qty) {
        if (available < qty) {
            // Throw a specific domain exception
            throw new InsufficientStockException(productId, qty, available);
        }
        this.available -= qty;
        this.reserved += qty;
    }

    public void cancel(int qty) {
        if (reserved < qty) {
            throw new IllegalStateException("Cannot cancel more than reserved");
        }
        this.reserved -= qty;
        this.available += qty;
    }
}
