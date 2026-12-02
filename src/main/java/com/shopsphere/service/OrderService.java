package com.shopsphere.service;

import com.shopsphere.dto.PlaceOrderRequest;
import com.shopsphere.exception.InsufficientStockException;
import com.shopsphere.exception.InvalidOrderStateException;
import com.shopsphere.exception.OrderNotFoundException;
import com.shopsphere.exception.ProductNotFoundException;
import com.shopsphere.model.Order;
import com.shopsphere.model.OrderStatus;
import com.shopsphere.model.Product;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order placeOrder(PlaceOrderRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ProductNotFoundException(request.productId()));

        if (product.getStock() < request.quantity()) {
            throw new InsufficientStockException(product.getName(), product.getStock(), request.quantity());
        }

        product.setStock(product.getStock() - request.quantity());
        productRepository.save(product);

        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(request.quantity()));
        Order order = new Order(product, request.customerName(), request.quantity(), total, OrderStatus.PENDING);
        return orderRepository.save(order);
    }

    public List<Order> getAll() {
        return orderRepository.findAllByOrderByIdDesc();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    /** Stretch goal: cancels a pending order and puts the stock back, all in one transaction. */
    @Transactional
    public Order cancelOrder(Long id) {
        Order order = getById(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStateException("Only PENDING orders can be cancelled; order " + id + " is " + order.getStatus());
        }
        Product product = order.getProduct();
        product.setStock(product.getStock() + order.getQuantity());
        productRepository.save(product);
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}
