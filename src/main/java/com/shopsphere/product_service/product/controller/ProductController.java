package com.shopsphere.product_service.product.controller;

import com.shopsphere.product_service.inventory.dto.StockAdjustmentRequest;
import com.shopsphere.product_service.inventory.service.InventoryService;
import com.shopsphere.product_service.product.dto.*;
import com.shopsphere.product_service.product.model.Product;
import com.shopsphere.product_service.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
 private final ProductService service; private final InventoryService inventory;
 public ProductController(ProductService service,InventoryService inventory){this.service=service;this.inventory=inventory;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public ProductResponse create(@Valid @RequestBody ProductRequest r){return service.create(r);}
 @GetMapping("/{id}") public ProductResponse getById(@PathVariable String id){return service.getById(id);}
 @GetMapping public List<ProductResponse> getAll(){return service.getAll();}
 @GetMapping("/search") public Page<ProductResponse> search(@RequestParam(required=false) String name,@RequestParam(required=false) String category,@RequestParam(required=false) BigDecimal minPrice,@RequestParam(required=false) BigDecimal maxPrice,@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="20") @Min(1) @Max(100) int size,@RequestParam(defaultValue="createdAt") String sortBy,@RequestParam(defaultValue="desc") String direction){
  if(minPrice!=null&&maxPrice!=null&&minPrice.compareTo(maxPrice)>0)throw new IllegalArgumentException("minPrice must be less than or equal to maxPrice");
  return service.search(name,category,minPrice,maxPrice,page,size,sortBy,direction);
 }
 @GetMapping("/low-stock") public List<ProductResponse> lowStock(@RequestParam(defaultValue="5") @Min(0) int threshold){return inventory.findLowStock(threshold).stream().map(this::toResponse).toList();}
 @PutMapping("/{id}") public ProductResponse update(@PathVariable String id,@Valid @RequestBody ProductRequest r){return service.update(id,r);}
 @PatchMapping("/{id}/stock") public ProductResponse adjustStock(@PathVariable String id,@Valid @RequestBody StockAdjustmentRequest r){return toResponse(inventory.adjustStock(id,r.quantityDelta()));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){service.delete(id);}
 private ProductResponse toResponse(Product p){return new ProductResponse(p.getId(),p.getName(),p.getDescription(),p.getCategory(),p.getPrice(),p.getStock(),p.getCreatedAt(),p.getUpdatedAt());}
}