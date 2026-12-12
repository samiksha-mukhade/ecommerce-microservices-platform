package com.ecommerce.product_service.service;

import com.ecommerce.product_service.entity.Product;
import com.ecommerce.product_service.event.OrderPlacedEvent;
import com.ecommerce.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final ProductRepository productRepository;
    @KafkaListener(
            topics = "order-placed-topic",
            groupId = "product-service-group-v2",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        System.out.println("======> KAFKA MESSAGE RECEIVED: Product ID = " + event.getProductId() + ", Qty = " + event.getQuantity());

        Product product = productRepository.findById(event.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + event.getProductId()));

        int updatedStock = product.getStockQuantity() - event.getQuantity();
        product.setStockQuantity(Math.max(updatedStock, 0));
        productRepository.save(product);

        System.out.println("======> STOCK UPDATED! New Stock: " + product.getStockQuantity());
    }

}
