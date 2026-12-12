package com.ecommerce.order_service.service;




import com.ecommerce.order_service.DTO.OrderResponseDto;

import java.util.List;

public interface IOrderService {
    OrderResponseDto placeOrder(Long userId);
    List<OrderResponseDto> getUserOrders(Long userId);
}
