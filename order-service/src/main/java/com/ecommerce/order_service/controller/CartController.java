package com.ecommerce.order_service.controller;

import com.ecommerce.order_service.DTO.CartItemRequestDto;
import com.ecommerce.order_service.DTO.CartItemResponseDto;
import com.ecommerce.order_service.service.ICartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final ICartService cartService;

    @PostMapping
    public ResponseEntity<CartItemResponseDto> addToCart(@RequestHeader("X-User-ID") Long userId,
                                                        @Valid @RequestBody CartItemRequestDto requestDto) {
        return new ResponseEntity<>(cartService.addToCart(userId, requestDto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponseDto>> getCartItems(@RequestHeader("X-User-ID") Long userId) {
        return ResponseEntity.ok(cartService.getCartItems(userId));
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeFromCart(@RequestHeader("X-User-ID") Long userId,
                                               @PathVariable Long productId) {
        cartService.removeFromCart(userId, productId);
        return ResponseEntity.noContent().build();
    }
}

