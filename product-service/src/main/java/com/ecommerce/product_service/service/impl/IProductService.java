package com.ecommerce.product_service.service.impl;


import com.ecommerce.product_service.DTO.ProductRequestDto;
import com.ecommerce.product_service.DTO.ProductResponseDto;

import java.util.List;

public interface IProductService {
    ProductResponseDto addProduct(ProductRequestDto requestDto);
    ProductResponseDto getProductById(Long id);
    List<ProductResponseDto> getAllProducts();
    void deleteProductById(Long id);
    ProductResponseDto updateProductById(Long id,ProductRequestDto requestDto);
    List<ProductResponseDto> getAllActiveProducts();
    List<ProductResponseDto> searchProducts(String keyword);

}
