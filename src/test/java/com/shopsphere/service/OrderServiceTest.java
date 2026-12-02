package com.shopsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.shopsphere.dto.PlaceOrderRequest;
import com.shopsphere.exception.*;
import com.shopsphere.model.Order;
import com.shopsphere.model.OrderStatus;
import com.shopsphere.model.Product;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private ProductRepository productRepository;
    @InjectMocks private OrderService orderService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product("Keyboard", "Mechanical", new BigDecimal("100.00"), 10);
        product.setId(1L);
    }

    @Test
    void placeOrder_success_returnsPendingOrderWithTotal() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.placeOrder(new PlaceOrderRequest(1L, 2, "Asha"));

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(0, new BigDecimal("200.00").compareTo(order.getTotalPrice()));
        assertEquals("Asha", order.getCustomerName());
    }

    @Test
    void placeOrder_insufficientStock_throwsAndDoesNotSave() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class,
                () -> orderService.placeOrder(new PlaceOrderRequest(1L, 11, "Asha")));

        verify(orderRepository, never()).save(any());
        assertEquals(10, product.getStock());
    }

    @Test
    void placeOrder_missingProduct_throwsProductNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> orderService.placeOrder(new PlaceOrderRequest(99L, 1, "Asha")));

        verify(orderRepository, never()).save(any());
    }

    @Test
    void placeOrder_validOrder_reducesStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.placeOrder(new PlaceOrderRequest(1L, 3, "Asha"));

        assertEquals(7, product.getStock());
        verify(productRepository).save(product);
    }

    @Test
    void cancelOrder_pending_restoresStockAndMarksCancelled() {
        product.setStock(7);
        Order order = new Order(product, "Asha", 3, new BigDecimal("300.00"), OrderStatus.PENDING);
        order.setId(5L);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order cancelled = orderService.cancelOrder(5L);

        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertEquals(10, product.getStock());
    }

    @Test
    void cancelOrder_alreadyCancelled_throwsInvalidState() {
        Order order = new Order(product, "Asha", 3, new BigDecimal("300.00"), OrderStatus.CANCELLED);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStateException.class, () -> orderService.cancelOrder(5L));
    }

    @Test
    void getById_missingOrder_throwsOrderNotFound() {
        when(orderRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getById(42L));
    }
}
