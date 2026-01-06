package com.shopping.platform.products.application.port.in;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String id) {
        super("Product with ID " + id + " not found");
    }
}
