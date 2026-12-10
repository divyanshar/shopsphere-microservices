package com.shopsphere.product_service.product.service;
import com.shopsphere.product_service.product.dto.*;
import com.shopsphere.product_service.product.model.Product;
import com.shopsphere.product_service.product.repository.ProductRepository;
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
 private final ProductRepository repository; private final MongoTemplate mongo;
 public ProductService(ProductRepository repository,MongoTemplate mongo){this.repository=repository;this.mongo=mongo;}
 public ProductResponse create(ProductRequest r){Instant now=Instant.now();return response(repository.save(new Product(UUID.randomUUID().toString(),r.name().trim(),r.description(),r.category().trim(),r.price(),r.stock(),now,now)));}
 public ProductResponse getById(String id){return repository.findById(id).map(this::response).orElseThrow(()->new ProductNotFoundException(id));}
 public List<ProductResponse> getAll(){return repository.findAll().stream().map(this::response).toList();}
 public ProductResponse update(String id,ProductRequest r){Product p=repository.findById(id).orElseThrow(()->new ProductNotFoundException(id));p.setName(r.name().trim());p.setDescription(r.description());p.setCategory(r.category().trim());p.setPrice(r.price());p.setStock(r.stock());p.setUpdatedAt(Instant.now());return response(repository.save(p));}
 public void delete(String id){if(!repository.existsById(id))throw new ProductNotFoundException(id);repository.deleteById(id);}
 public Page<ProductResponse> search(String name,String category,BigDecimal min,BigDecimal max,int page,int size,String sortBy,String direction){
  List<Criteria> filters=new ArrayList<>();
  if(name!=null&&!name.isBlank())filters.add(Criteria.where("name").regex(Pattern.quote(name.trim()),"i"));
  if(category!=null&&!category.isBlank())filters.add(Criteria.where("category").regex("^"+Pattern.quote(category.trim())+"$","i"));
  if(min!=null||max!=null){Criteria price=Criteria.where("price");if(min!=null)price.gte(min);if(max!=null)price.lte(max);filters.add(price);}
  Query q=new Query();if(!filters.isEmpty())q.addCriteria(new Criteria().andOperator(filters.toArray(Criteria[]::new)));
  long total=mongo.count(q,Product.class);
  String safe=Set.of("name","price","createdAt","updatedAt","stock").contains(sortBy)?sortBy:"createdAt";
  Sort.Direction dir="asc".equalsIgnoreCase(direction)?Sort.Direction.ASC:Sort.Direction.DESC;
  Pageable pageable=PageRequest.of(page,size,Sort.by(dir,safe));q.with(pageable);
  return new PageImpl<>(mongo.find(q,Product.class).stream().map(this::response).toList(),pageable,total);
 }
 private ProductResponse response(Product p){return new ProductResponse(p.getId(),p.getName(),p.getDescription(),p.getCategory(),p.getPrice(),p.getStock(),p.getCreatedAt(),p.getUpdatedAt());}
}