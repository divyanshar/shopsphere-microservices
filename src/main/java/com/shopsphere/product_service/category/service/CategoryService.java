package com.shopsphere.product_service.category.service;
import com.shopsphere.product_service.product.model.Product;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CategoryService {
 private final MongoTemplate mongoTemplate;
 public CategoryService(MongoTemplate mongoTemplate){this.mongoTemplate=mongoTemplate;}
 public List<String> getCategories(){
  return mongoTemplate.query(Product.class).distinct("category").as(String.class).all().stream()
   .filter(category->category!=null&&!category.isBlank())
   .sorted(String.CASE_INSENSITIVE_ORDER).toList();
 }
}