package com.shopsphere.product_service.common;
import com.shopsphere.product_service.inventory.service.InsufficientStockException;
import com.shopsphere.product_service.product.service.ProductNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(ProductNotFoundException.class) public ResponseEntity<ApiError> notFound(ProductNotFoundException ex,HttpServletRequest req){return build(HttpStatus.NOT_FOUND,ex.getMessage(),req,Map.of());}
 @ExceptionHandler(InsufficientStockException.class) public ResponseEntity<ApiError> insufficient(InsufficientStockException ex,HttpServletRequest req){return build(HttpStatus.CONFLICT,ex.getMessage(),req,Map.of());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex,HttpServletRequest req){Map<String,String> errors=new LinkedHashMap<>();ex.getBindingResult().getFieldErrors().forEach(e->errors.putIfAbsent(e.getField(),e.getDefaultMessage()));return build(HttpStatus.BAD_REQUEST,"Request validation failed",req,errors);}
 @ExceptionHandler({ConstraintViolationException.class,IllegalArgumentException.class}) public ResponseEntity<ApiError> badRequest(RuntimeException ex,HttpServletRequest req){return build(HttpStatus.BAD_REQUEST,ex.getMessage(),req,Map.of());}
 @ExceptionHandler(Exception.class) public ResponseEntity<ApiError> unexpected(Exception ex,HttpServletRequest req){return build(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected error occurred",req,Map.of());}
 private ResponseEntity<ApiError> build(HttpStatus s,String m,HttpServletRequest r,Map<String,String> e){return ResponseEntity.status(s).body(new ApiError(Instant.now(),s.value(),s.getReasonPhrase(),m,r.getRequestURI(),e));}
}