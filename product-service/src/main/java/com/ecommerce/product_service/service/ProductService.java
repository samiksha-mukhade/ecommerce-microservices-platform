package com.ecommerce.product_service.service;



import com.ecommerce.product_service.DTO.ProductRequestDto;
import com.ecommerce.product_service.DTO.ProductResponseDto;
import com.ecommerce.product_service.entity.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import com.ecommerce.product_service.service.impl.IProductService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService implements IProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @CacheEvict(value = "allProducts", allEntries = true)
    public ProductResponseDto addProduct(ProductRequestDto requsetDto) {
        Product product=new Product();
        updateProductFromRequest(product,requsetDto);
        Product saved=productRepository.save(product);
        return mapToProductResponse(saved);
    }

    @Override
    @Cacheable(value = "products", key = "#id")
    public ProductResponseDto getProductById(Long id) {
        Product product=productRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Product not found :"+id));
        return mapToProductResponse(product);
    }

    @Override
    @Cacheable(value = "allProducts")
    public List<ProductResponseDto> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @CacheEvict(value = {"products", "allProducts"}, allEntries = true)
    public void deleteProductById(Long id) {
        Product product=productRepository.
                findById(id).orElseThrow(()->new RuntimeException("Product not found with :"+id));
        productRepository.delete(product);
    }

    @Override
    @CachePut(value = "products", key = "#id")
    @CacheEvict(value = "allProducts", allEntries = true)
    public ProductResponseDto updateProductById(Long id, ProductRequestDto requestDto) {
        Product existingproduct=productRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Product not found :"));
        updateProductFromRequest(existingproduct,requestDto);
        Product updated=productRepository.save(existingproduct);
        return mapToProductResponse(updated);
    }

    @Override
    public List<ProductResponseDto> getAllActiveProducts() {
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponseDto> searchProducts(String keyword) {
        return productRepository.searchProducts(keyword).
                stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }


    private void updateProductFromRequest (Product product, ProductRequestDto requestDto){
        product.setName(requestDto.getName());
        product.setCategory(requestDto.getCategory());
        product.setDescription(requestDto.getDescription());
        product.setPrice(requestDto.getPrice());
        product.setStockQuantity(requestDto.getStockQuantity());
        product.setImageurl(requestDto.getImageurl());
    }

    private ProductResponseDto mapToProductResponse(Product product){
        ProductResponseDto responseDto=new ProductResponseDto();
        responseDto.setId(product.getId());
        responseDto.setName(product.getName());
        responseDto.setDescription(product.getDescription());
        responseDto.setCategory(product.getCategory());
        responseDto.setPrice(product.getPrice());
        responseDto.setStockQuantity(product.getStockQuantity());
        responseDto.setImageurl(product.getImageurl());
        responseDto.setActive(product.getActive());
        return responseDto;
    }
}
