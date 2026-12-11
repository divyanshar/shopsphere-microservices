package com.shopsphere.product_service.inventory.dto;

import jakarta.validation.constraints.NotNull;

public record StockAdjustmentRequest(
        @NotNull(message = "Quantity delta is required") Integer quantityDelta
) {
}