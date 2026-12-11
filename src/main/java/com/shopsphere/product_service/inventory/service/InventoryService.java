package com.shopsphere.product_service.inventory.service;

import com.shopsphere.product_service.product.model.Product;
import com.shopsphere.product_service.product.service.ProductNotFoundException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class InventoryService {
    private final MongoTemplate mongoTemplate;

    public InventoryService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public Product adjustStock(String productId, int quantityDelta) {
        if (quantityDelta == 0) {
            throw new IllegalArgumentException("Quantity delta must not be zero");
        }

        Query query = Query.query(Criteria.where("_id").is(productId));
        if (quantityDelta < 0) {
            query.addCriteria(Criteria.where("stock").gte(Math.abs(quantityDelta)));
        }

        Update update = new Update()
                .inc("stock", quantityDelta)
                .set("updatedAt", Instant.now());

        Product updated = mongoTemplate.findAndModify(query, update, Product.class);
        if (updated == null) {
            if (!mongoTemplate.exists(Query.query(Criteria.where("_id").is(productId)), Product.class)) {
                throw new ProductNotFoundException(productId);
            }
            throw new InsufficientStockException(productId);
        }
        return updated;
    }
}