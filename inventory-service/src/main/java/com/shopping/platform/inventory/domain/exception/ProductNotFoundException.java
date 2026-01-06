package com.shopping.platform.inventory.domain.exception;

/**
 * Thrown when an inventory lookup fails for a specific product.
 */
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String productId) {
        super("Inventory record not found for product: " + productId);
    }
}
