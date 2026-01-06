package com.shopping.platform.orders.domain.model;

public enum OrderStatus {
    CREATED,
    INVENTORY_RESERVED,
    INVENTORY_FAILED,
    CANCELLED,
    COMPLETED
}