package com.guneysaga.order.controller;

import com.guneysaga.common.dtos.CreateOrderRequest;
import com.guneysaga.order.model.Order;
import com.guneysaga.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private  final OrderService orderService;

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request) {
        log.info("Received order creation request for customer: {}", request.getCustomerId());
        Order createdOrder = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(@PathVariable UUID orderId) {
        log.info("Fetching order with ID: {}", orderId);

        // Call the service layer to find the order by ID
        return orderService.getOrderById(orderId)
                .map(ResponseEntity::ok) // If found, return 200 OK with the order
                .orElse(ResponseEntity.notFound().build()); // If not found, return 404 Not Found
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        log.info("Fetching all orders.");
        List<Order> orders = orderService.getAllOrders(); // Add this method to OrderService
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable UUID orderId) {
        log.info("Received request to cancel order with ID: {}", orderId);
        // Check if the order exists before attempting to cancel
        if (orderService.getOrderById(orderId).isPresent()) {
            orderService.cancelOrder(orderId, "Client initiated cancellation");
            return ResponseEntity.status(HttpStatus.ACCEPTED).build(); // Accepted for processing
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
