package com.shopsphere.product_service.product.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        String id,
        String name,
        String description,
        String category,
        BigDecimal price,
        Integer stock,
        Instant createdAt,
        Instant updatedAt
) {}