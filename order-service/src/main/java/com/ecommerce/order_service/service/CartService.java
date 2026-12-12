package com.ecommerce.order_service.service;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.web.client.ResourceAccessException;



import com.ecommerce.order_service.DTO.CartItemRequestDto;
import com.ecommerce.order_service.DTO.CartItemResponseDto;
import com.ecommerce.order_service.DTO.ProductResponseDto;
import com.ecommerce.order_service.DTO.UserResponseDto;
import com.ecommerce.order_service.entity.CartItem;
import com.ecommerce.order_service.repository.CartItemRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService implements ICartService {

    private final CartItemRepository cartItemRepository;
    private final RestClient.Builder restClientBuilder;


    @Override
    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackAddToCart")
    public CartItemResponseDto addToCart(Long userId, CartItemRequestDto requestDto) {
        // १. user-service (Port 8081) ला कॉल करून युजर खरा आहे का ते तपासा
        UserResponseDto user = restClientBuilder.build()
                .get()
                .uri("http://localhost:8081/api/users/" + userId)
                .retrieve()
                .body(UserResponseDto.class);

        if (user == null) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        // २. product-service (Port 8082) ला कॉल करून प्रोडक्ट आणि स्टॉक तपासा
        ProductResponseDto product = restClientBuilder.build()
                .get()
                .uri("http://localhost:8082/api/products/" + requestDto.getProductId())
                .retrieve()
                .body(ProductResponseDto.class);

        if (product == null || !Boolean.TRUE.equals(product.getActive())) {
            throw new RuntimeException("Product not available with id: " + requestDto.getProductId());
        }

        if (product.getStockQuantity() < requestDto.getQuantity()) {
            throw new RuntimeException("Insufficient stock available");
        }

        // ३. कार्टमध्ये आधीच हा आयटम आहे का ते तपासा
        Optional<CartItem> existingOpt = cartItemRepository.findByUserIdAndProductId(userId, requestDto.getProductId());
        CartItem cartItem;

        if (existingOpt.isPresent()) {
            cartItem = existingOpt.get();
            cartItem.setQuantity(cartItem.getQuantity() + requestDto.getQuantity());
        } else {
            cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(requestDto.getProductId());
            cartItem.setQuantity(requestDto.getQuantity());
        }

        cartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        CartItem savedItem = cartItemRepository.save(cartItem);

        return mapToCartResponse(savedItem, product.getName());
    }
    // ही सुधारित Fallback मेथड पेस्ट करा:
    public CartItemResponseDto fallbackAddToCart(Long userId, CartItemRequestDto requestDto, Throwable throwable) {
        // १. जर सर्व्हर खरोखर बंद असेल (ResourceAccessException) किंवा सर्किट ओपन असेल तरच Fallback दाखवा
        if (throwable instanceof ResourceAccessException || throwable instanceof CallNotPermittedException) {
            CartItemResponseDto fallbackResponse = new CartItemResponseDto();
            fallbackResponse.setProductId(requestDto.getProductId());
            fallbackResponse.setProductName("Service Unavailable! Please try again later.");
            fallbackResponse.setQuantity(0);
            fallbackResponse.setPrice(BigDecimal.ZERO);
            return fallbackResponse;
        }

        // २. बाकी सर्व बिझनेस एरर्स (जसे की 404 Not Found किंवा Insufficient stock) थेट GlobalExceptionHandler कडे पाठवा!
        if (throwable instanceof RuntimeException runtimeException) {
            throw runtimeException;
        }
        throw new RuntimeException(throwable.getMessage());
    }


    @Override
    public List<CartItemResponseDto> getCartItems(Long userId) {
        return cartItemRepository.findByUserId(userId).stream().map(item -> {
            ProductResponseDto product = restClientBuilder.build()
                    .get()
                    .uri("http://localhost:8082/api/products/" + item.getProductId())
                    .retrieve()
                    .body(ProductResponseDto.class);

            String productName = (product != null) ? product.getName() : "Unknown Product";
            return mapToCartResponse(item, productName);
        }).toList();
    }

    @Override
    @Transactional
    public void removeFromCart(Long userId, Long productId) {
        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));
        cartItemRepository.delete(item);
    }

    private CartItemResponseDto mapToCartResponse(CartItem item, String productName) {
        CartItemResponseDto dto = new CartItemResponseDto();
        dto.setId(item.getId());
        dto.setProductId(item.getProductId());
        dto.setProductName(productName);
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice());
        return dto;
    }
}

