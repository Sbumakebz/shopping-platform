package com.shopping.platform.inventory.domain.exception;

import lombok.Getter;

/**
 * Thrown when a reservation is requested for more items than are currently available.
 */
@Getter
public class InsufficientStockException extends RuntimeException {

    private final String productId;
    private final int requested;
    private final int available;

    public InsufficientStockException(String productId, int requested, int available) {
        super(String.format("Insufficient stock for product %s. Requested: %d, Available: %d",
                productId, requested, available));
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }
}
