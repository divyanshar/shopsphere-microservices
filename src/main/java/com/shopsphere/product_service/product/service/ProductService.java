package com.shopsphere.product_service.product.service;

import com.shopsphere.product_service.product.dto.ProductRequest;
import com.shopsphere.product_service.product.dto.ProductResponse;
import com.shopsphere.product_service.product.model.Product;
import com.shopsphere.product_service.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse create(ProductRequest request) {
        Instant now = Instant.now();
        Product product = new Product(UUID.randomUUID().toString(), request.name().trim(),
                request.description(), request.category().trim(), request.price(),
                request.stock(), now, now);
        return toResponse(repository.save(product));
    }

    public ProductResponse getById(String id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public List<ProductResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public ProductResponse update(String id, ProductRequest request) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setCategory(request.category().trim());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setUpdatedAt(Instant.now());
        return toResponse(repository.save(product));
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getCategory(), product.getPrice(), product.getStock(),
                product.getCreatedAt(), product.getUpdatedAt());
    }
}