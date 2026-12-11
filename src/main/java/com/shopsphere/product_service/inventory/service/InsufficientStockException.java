package com.shopsphere.product_service.inventory.service;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productId) {
        super("Insufficient stock to complete adjustment for product: " + productId);
    }
}