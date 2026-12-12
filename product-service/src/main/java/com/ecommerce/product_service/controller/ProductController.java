package com.ecommerce.product_service.controller;


import com.ecommerce.product_service.DTO.ProductRequestDto;
import com.ecommerce.product_service.DTO.ProductResponseDto;
import com.ecommerce.product_service.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    @PostMapping("/create")
    public ResponseEntity<ProductResponseDto> createProduct(@Valid @RequestBody ProductRequestDto requestDto){
        ProductResponseDto responseDto=productService.addProduct(requestDto);
        return new ResponseEntity<>(responseDto,HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProductById(@PathVariable Long id){
        ProductResponseDto responseDto=productService.getProductById(id);
        return ResponseEntity.ok(responseDto);
    }
    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProduct(){
        List<ProductResponseDto> responseDtos=productService.getAllProducts();
        return ResponseEntity.ok(responseDtos);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteById(@PathVariable Long id){
        productService.deleteProductById(id);
        return ResponseEntity.ok("Product deleted successfully......");
    }
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> updateProductById(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDto requestDto){
        ProductResponseDto responseDto=productService.updateProductById(id,requestDto);
        return ResponseEntity.ok(responseDto);
    }
    @GetMapping("/active")
    public ResponseEntity<List<ProductResponseDto>> getAllActiveProducts() {
        return ResponseEntity.ok(productService.getAllActiveProducts());
    }


    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDto>> searchProducts(@RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }
}
