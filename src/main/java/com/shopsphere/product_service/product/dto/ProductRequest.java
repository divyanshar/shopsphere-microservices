package com.shopsphere.product_service.product.dto;

import java.math.BigDecimal;

public record ProductRequest(
        String name,
        String description,
        String category,
        BigDecimal price,
        Integer stock
) {}