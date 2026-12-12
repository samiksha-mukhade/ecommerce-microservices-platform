package com.ecommerce.order_service.service;
import com.ecommerce.order_service.event.OrderPlacedEvent;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.ResourceAccessException;


import com.ecommerce.order_service.DTO.OrderItemDto;
import com.ecommerce.order_service.DTO.OrderResponseDto;
import com.ecommerce.order_service.DTO.ProductResponseDto;
import com.ecommerce.order_service.entity.CartItem;
import com.ecommerce.order_service.entity.Order;
import com.ecommerce.order_service.entity.OrderItem;
import com.ecommerce.order_service.entity.OrderStatus;
import com.ecommerce.order_service.repository.CartItemRepository;
import com.ecommerce.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService implements IOrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final RestClient.Builder restClientBuilder;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;



    @Override
    @Transactional
    public OrderResponseDto placeOrder(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty! Cannot place order.");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.CONFIRMED);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            // product-service कडून प्रोडक्टची खात्री करा
            ProductResponseDto product = restClientBuilder.build()
                    .get()
                    .uri("http://localhost:8082/api/products/" + cartItem.getProductId())
                    .retrieve()
                    .body(ProductResponseDto.class);

            if (product == null || product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Product out of stock: " + cartItem.getProductId());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getPrice());
            orderItems.add(orderItem);

            totalAmount = totalAmount.add(cartItem.getPrice());
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);
        // <--- २. इथे ऑर्डर सेव्ह झाल्यानंतर लगेच Kafka ला मेसेज पाठवला जातो:
        for (OrderItem item : savedOrder.getItems()) {
            OrderPlacedEvent event = new OrderPlacedEvent(item.getProductId(), item.getQuantity());
            kafkaTemplate.send("order-placed-topic", event);
        }

        cartItemRepository.deleteByUserId(userId);

        return mapToOrderResponse(savedOrder);
    }

    @Override
    public List<OrderResponseDto> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    private OrderResponseDto mapToOrderResponse(Order order) {
        OrderResponseDto responseDto = new OrderResponseDto();
        responseDto.setId(order.getId());
        responseDto.setTotalAmount(order.getTotalAmount());
        responseDto.setStatus(order.getStatus());
        responseDto.setCreatedAt(order.getCreatedAt());

        List<OrderItemDto> itemDtos = order.getItems().stream().map(item -> {
            ProductResponseDto product = restClientBuilder.build()
                    .get()
                    .uri("http://localhost:8082/api/products/" + item.getProductId())
                    .retrieve()
                    .body(ProductResponseDto.class);

            OrderItemDto dto = new OrderItemDto();
            dto.setId(item.getId());
            dto.setProductId(item.getProductId());
            dto.setProductName(product != null ? product.getName() : "Product #" + item.getProductId());
            dto.setQuantity(item.getQuantity());
            dto.setPrice(item.getPrice());
            return dto;
        }).toList();

        responseDto.setItems(itemDtos);
        return responseDto;
    }
}
