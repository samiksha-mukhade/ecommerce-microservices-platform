package com.ecommerce.product_service.service;


import com.ecommerce.product_service.DTO.ProductResponseDto;
import com.ecommerce.product_service.entity.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // १. Mockito चालू केले
class ProductServiceTest {

    @Mock // २. नकली डेटाबेस (Dummy Repository) बनवले
    private ProductRepository productRepository;

    @InjectMocks // ३. खऱ्या ProductService मध्ये वरचा नकली डेटाबेस टाकला
    private ProductService productService;

    @Test // ४. ही आपली पहिली परीक्षा (Test Case) आहे
    void shouldReturnProduct_WhenProductIdExists() {
        // ARRANGE (तयारी: नकली प्रोडक्ट बनवून डेटाबेसला शिकवले)
        Product dummyProduct = new Product();
        dummyProduct.setId(1L);
        dummyProduct.setName("Apple iPhone 15");
        dummyProduct.setPrice(new BigDecimal("79999.00"));
        dummyProduct.setStockQuantity(10);

        when(productRepository.findById(1L)).thenReturn(Optional.of(dummyProduct));

        // ACT (कृती: खऱ्या सर्व्हिसची मेथड चालवली)
        ProductResponseDto result = productService.getProductById(1L);

        // ASSERT (तपासणी: आलेले उत्तर बरोबर आहे का ते तपासले)
        assertNotNull(result);
        assertEquals("Apple iPhone 15", result.getName());
        assertEquals(10, result.getStockQuantity());

    }
    @Test // २. निगेटिव्ह टेस्ट: जर प्रोडक्ट डेटाबेसमध्ये नसेल तर एरर आला पाहिजे
    void shouldThrowException_WhenProductIdDoesNotExist() {
        // ARRANGE: डेटाबेसला सांगितले की ID 99 साठी रिकामा (Empty) डेटा दे
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT & ASSERT: जेव्हा 99L मागितला जाईल, तेव्हा RuntimeException आलाच पाहिजे!
        assertThrows(RuntimeException.class, () -> {
            productService.getProductById(99L);
        });
    }

}
