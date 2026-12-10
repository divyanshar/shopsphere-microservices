package com.shopsphere.product_service.product.service;

import com.shopsphere.product_service.product.dto.ProductRequest;
import com.shopsphere.product_service.product.model.Product;
import com.shopsphere.product_service.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {
 private ProductRepository repository;
 private ProductService service;
 @BeforeEach void setUp(){repository=mock(ProductRepository.class);service=new ProductService(repository,mock(MongoTemplate.class));}
 @Test void createGeneratesIdAndTimestamps(){
  when(repository.save(any(Product.class))).thenAnswer(inv->inv.getArgument(0));
  var response=service.create(new ProductRequest(" Keyboard ","Mechanical keyboard","Accessories",new BigDecimal("79.99"),12));
  assertNotNull(response.id());assertEquals("Keyboard",response.name());
  assertEquals(0,new BigDecimal("79.99").compareTo(response.price()));
  assertNotNull(response.createdAt());assertEquals(response.createdAt(),response.updatedAt());
 }
 @Test void getByIdReturnsExistingProduct(){
  Instant now=Instant.now();when(repository.findById("p-1")).thenReturn(Optional.of(new Product("p-1","Mouse","Wireless","Accessories",new BigDecimal("25"),5,now,now)));
  assertEquals("Mouse",service.getById("p-1").name());
 }
 @Test void getByIdThrowsWhenMissing(){
  when(repository.findById("missing")).thenReturn(Optional.empty());
  assertThrows(ProductNotFoundException.class,()->service.getById("missing"));
 }
 @Test void deleteDoesNotDeleteUnknownProduct(){
  when(repository.existsById("missing")).thenReturn(false);
  assertThrows(ProductNotFoundException.class,()->service.delete("missing"));
  verify(repository,never()).deleteById(any());
 }
}