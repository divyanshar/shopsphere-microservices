package com.shopsphere.product_service.category.controller;
import com.shopsphere.product_service.category.service.CategoryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {
 private final CategoryService categoryService;
 public CategoryController(CategoryService categoryService){this.categoryService=categoryService;}
 @GetMapping public List<String> getCategories(){return categoryService.getCategories();}
}