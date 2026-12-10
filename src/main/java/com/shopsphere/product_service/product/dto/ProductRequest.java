package com.shopsphere.product_service.product.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductRequest(
 @NotBlank(message="Product name is required") @Size(max=120) String name,
 @Size(max=1000) String description,
 @NotBlank(message="Product category is required") @Size(max=80) String category,
 @NotNull(message="Product price is required") @DecimalMin(value="0.01",message="Price must be greater than zero") BigDecimal price,
 @NotNull(message="Stock quantity is required") @Min(value=0,message="Stock cannot be negative") Integer stock
) {}