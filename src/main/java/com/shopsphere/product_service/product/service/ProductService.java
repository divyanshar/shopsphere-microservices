package com.shopsphere.product_service.product.service;

import com.shopsphere.product_service.product.dto.ProductRequest;
import com.shopsphere.product_service.product.dto.ProductResponse;
import com.shopsphere.product_service.product.model.Product;
import com.shopsphere.product_service.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository repository;
    private final MongoTemplate mongo;

    public ProductService(ProductRepository repository, MongoTemplate mongo) {
        this.repository = repository;
        this.mongo = mongo;
    }

    public ProductResponse create(ProductRequest request) {
        Instant now = Instant.now();
        Product saved = repository.save(new Product(UUID.randomUUID().toString(),
                request.name().trim(), request.description(), request.category().trim(),
                request.price(), request.stock(), now, now));
        log.info("Created product id={} category={}", saved.getId(), saved.getCategory());
        return response(saved);
    }

    public ProductResponse getById(String id) {
        return repository.findById(id).map(this::response)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public List<ProductResponse> getAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    public ProductResponse update(String id, ProductRequest request) {
        Product product = repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setCategory(request.category().trim());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setUpdatedAt(Instant.now());
        Product saved = repository.save(product);
        log.info("Updated product id={}", id);
        return response(saved);
    }

    public void delete(String id) {
        if (!repository.existsById(id)) throw new ProductNotFoundException(id);
        repository.deleteById(id);
        log.info("Deleted product id={}", id);
    }

    public Page<ProductResponse> search(String name, String category, BigDecimal min, BigDecimal max,
                                        int page, int size, String sortBy, String direction) {
        List<Criteria> filters = new ArrayList<>();
        if (name != null && !name.isBlank())
            filters.add(Criteria.where("name").regex(Pattern.quote(name.trim()), "i"));
        if (category != null && !category.isBlank())
            filters.add(Criteria.where("category").regex("^" + Pattern.quote(category.trim()) + "$", "i"));
        if (min != null || max != null) {
            Criteria price = Criteria.where("price");
            if (min != null) price.gte(min);
            if (max != null) price.lte(max);
            filters.add(price);
        }
        Query query = new Query();
        if (!filters.isEmpty()) query.addCriteria(new Criteria().andOperator(filters.toArray(Criteria[]::new)));
        long total = mongo.count(query, Product.class);
        String safeSort = Set.of("name", "price", "createdAt", "updatedAt", "stock").contains(sortBy)
                ? sortBy : "createdAt";
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, safeSort));
        query.with(pageable);
        List<ProductResponse> content = mongo.find(query, Product.class).stream().map(this::response).toList();
        log.debug("Product search returned {} of {} records (page={}, size={})", content.size(), total, page, size);
        return new PageImpl<>(content, pageable, total);
    }

    private ProductResponse response(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getCategory(), product.getPrice(), product.getStock(),
                product.getCreatedAt(), product.getUpdatedAt());
    }
}