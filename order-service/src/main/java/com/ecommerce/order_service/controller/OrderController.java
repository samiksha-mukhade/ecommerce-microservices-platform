package com.ecommerce.order_service.controller;

import com.ecommerce.order_service.DTO.OrderResponseDto;
import com.ecommerce.order_service.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final IOrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> placeOrder(@RequestHeader("X-User-ID") Long userId) {
        return new ResponseEntity<>(orderService.placeOrder(userId), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDto>> getUserOrders(@RequestHeader("X-User-ID") Long userId) {
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }
}

