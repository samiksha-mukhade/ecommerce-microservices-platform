package com.ecommerce.order_service.service;

import com.ecommerce.order_service.DTO.OrderResponseDto;
import com.ecommerce.order_service.DTO.ProductResponseDto;
import com.ecommerce.order_service.entity.CartItem;
import com.ecommerce.order_service.entity.Order;
import com.ecommerce.order_service.event.OrderPlacedEvent;
import com.ecommerce.order_service.repository.CartItemRepository;
import com.ecommerce.order_service.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    // RestClient.Builder ची चेन (.build().get().uri().retrieve().body()) सोप्या पद्धतीने मॉक करण्यासाठी RETURNS_DEEP_STUBS वापरले आहे
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RestClient.Builder restClientBuilder;

    @Mock
    private KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldThrowException_WhenCartIsEmpty() {
        // ARRANGE: युजर १ ची कार्ट रिकामी दाखवली
        when(cartItemRepository.findByUserId(1L)).thenReturn(Collections.emptyList());

        // ACT & ASSERT: रिकामा कार्ट असल्यास ऑर्डर न होता एरर आला पाहिजे
        assertThrows(RuntimeException.class, () -> orderService.placeOrder(1L));

        // खात्री करा की डेटाबेसमध्ये काहीही सेव्ह झाले नाही आणि Kafka ला मेसेज गेला नाही
        verify(orderRepository, never()).save(any());
        verify(kafkaTemplate, never()).send(anyString(), any());
    }

    @Test
    void shouldPlaceOrderAndPublishKafkaEvent_WhenCartHasItems() {
        // ARRANGE: १. युजर १ च्या कार्टमध्ये १ आयफोन ठेवला
        CartItem cartItem = new CartItem();
        cartItem.setUserId(1L);
        cartItem.setProductId(10L);
        cartItem.setQuantity(2);
        cartItem.setPrice(new BigDecimal("150000.00"));

        when(cartItemRepository.findByUserId(1L)).thenReturn(List.of(cartItem));

        // २. Product Service कडून मिळणारा नकली रिस्पॉन्स (स्टॉक १० उपलब्ध आहे)
        ProductResponseDto dummyProduct = new ProductResponseDto();
        dummyProduct.setId(10L);
        dummyProduct.setName("Apple iPhone 15");
        dummyProduct.setStockQuantity(10);

        when(restClientBuilder.build()
                .get()
                .uri(anyString())
                .retrieve()
                .body(ProductResponseDto.class))
                .thenReturn(dummyProduct);

        // ३. डेटाबेसमध्ये ऑर्डर सेव्ह झाल्यावर तीच ऑर्डर परत दिली
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        // ACT: ऑर्डर प्लेस केली
        OrderResponseDto response = orderService.placeOrder(1L);

        // ASSERT: सर्व काही बरोबर घडले का हे तपासले
        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(new BigDecimal("150000.00"), response.getTotalAmount());

        // खात्री करा की Kafka ला बरोबर १ वेळा मेसेज गेला आणि कार्ट रिकामी झाली!
        verify(kafkaTemplate, times(1)).send(eq("order-placed-topic"), any(OrderPlacedEvent.class));
        verify(cartItemRepository, times(1)).deleteByUserId(1L);
    }
}
