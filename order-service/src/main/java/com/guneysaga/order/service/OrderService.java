package com.guneysaga.order.service;

import com.guneysaga.common.dtos.CreateOrderRequest;
import com.guneysaga.common.events.OrderCancelledEvent;
import com.guneysaga.common.events.OrderInitiatedEvent;
import com.guneysaga.order.kafka.OrderEventProducer;
import com.guneysaga.order.model.Order;
import com.guneysaga.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j // For logging
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Transactional // Ensures the database operation and event publishing are a single transaction
    public Order createOrder(CreateOrderRequest request) {
        log.info("Attempting to create new order for customerId: {}", request.getCustomerId());

        // 1. Convert DTO to Entity
        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setTotalAmount(request.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        order.setOrderDate(Instant.now());
        order.setLastUpdatedDate(Instant.now());
        order.setStatus(Order.OrderStatus.PENDING); // Set initial SAGA status

        // Convert DTO items to Entity items
        List<Order.OrderItem> orderItems = request.getItems().stream()
                .map(itemDto -> new Order.OrderItem(itemDto.getProductId(), itemDto.getQuantity(), itemDto.getUnitPrice()))
                .collect(Collectors.toList());
        order.setItems(orderItems);

        // 2. Save the order to the database (local transaction)
        Order savedOrder = orderRepository.save(order);
        log.info("Order created and saved with ID: {} and status: {}", savedOrder.getId(), savedOrder.getStatus());

        // 3. Publish OrderCreatedEvent to Kafka (initiates the SAGA)
        OrderInitiatedEvent orderInitiatedEvent = new OrderInitiatedEvent(
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getTotalAmount(),
                savedOrder.getItems().stream()
                        .map(item -> new OrderInitiatedEvent.OrderItem(item.getProductId(), item.getQuantity(), item.getUnitPrice()))
                        .collect(Collectors.toList()),
                Instant.now()
        );
        orderEventProducer.publishOrderInitiatedEvent(orderInitiatedEvent);
        log.info("OrderCreatedEvent published for Order ID: {}", savedOrder.getId());

        return savedOrder;
    }

    public Optional<Order> getOrderById(UUID orderId) {
        return orderRepository.findById(orderId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public void updateOrderStatus(UUID orderId, Order.OrderStatus newStatus) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(newStatus);
            order.setLastUpdatedDate(Instant.now());
            orderRepository.save(order);
            log.info("Order ID: {} status updated to: {}", orderId, newStatus);
        });
    }

    @Transactional
    public void cancelOrder(UUID orderId, String reason) {
        orderRepository.findById(orderId).ifPresent(order -> {
            if (order.getStatus() != Order.OrderStatus.CANCELLED) {
                order.setStatus(Order.OrderStatus.CANCELLED);
                order.setLastUpdatedDate(Instant.now());
                orderRepository.save(order);
                log.warn("Order ID: {} cancelled due to: {}", orderId, reason);

                // Publish OrderCancelledEvent to trigger compensation in other services
                OrderCancelledEvent orderCancelledEvent = new OrderCancelledEvent(
                        orderId,
                        reason,
                        Instant.now()
                );
                orderEventProducer.publishOrderCancelledEvent(orderCancelledEvent);
                log.info("OrderCancelledEvent published for Order ID: {}", orderId);
            }
        });
    }
}