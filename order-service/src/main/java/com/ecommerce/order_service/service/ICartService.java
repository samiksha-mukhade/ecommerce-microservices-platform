package com.ecommerce.order_service.service;




import com.ecommerce.order_service.DTO.CartItemRequestDto;
import com.ecommerce.order_service.DTO.CartItemResponseDto;

import java.util.List;

public interface ICartService {
    CartItemResponseDto addToCart(Long userId, CartItemRequestDto requestDto);
    List<CartItemResponseDto> getCartItems(Long userId);
    void removeFromCart(Long userId, Long productId);
}

