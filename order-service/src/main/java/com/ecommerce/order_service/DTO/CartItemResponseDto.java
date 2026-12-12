package com.ecommerce.order_service.DTO;


import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemResponseDto {
    private Long id;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal price;
}
