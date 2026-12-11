package com.shopsphere.product_service.inventory.service;

import com.shopsphere.product_service.product.model.Product;
import com.shopsphere.product_service.product.service.ProductNotFoundException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service
public class InventoryService {
 private final MongoTemplate mongoTemplate;
 public InventoryService(MongoTemplate mongoTemplate){this.mongoTemplate=mongoTemplate;}
 public Product adjustStock(String productId,int quantityDelta){
  if(quantityDelta==0)throw new IllegalArgumentException("Quantity delta must not be zero");
  Query query=Query.query(Criteria.where("_id").is(productId));
  if(quantityDelta<0)query.addCriteria(Criteria.where("stock").gte(Math.abs(quantityDelta)));
  Product updated=mongoTemplate.findAndModify(query,new Update().inc("stock",quantityDelta).set("updatedAt",Instant.now()),Product.class);
  if(updated==null){
   if(!mongoTemplate.exists(Query.query(Criteria.where("_id").is(productId)),Product.class))throw new ProductNotFoundException(productId);
   throw new InsufficientStockException(productId);
  }
  return updated;
 }
 public List<Product> findLowStock(int threshold){
  if(threshold<0)throw new IllegalArgumentException("Stock threshold cannot be negative");
  return mongoTemplate.find(Query.query(Criteria.where("stock").lte(threshold)).with(org.springframework.data.domain.Sort.by("stock").ascending()),Product.class);
 }
}