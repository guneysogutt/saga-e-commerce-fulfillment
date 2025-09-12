package com.guneysaga.order.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID customerId;
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Instant orderDate;
    private Instant lastUpdatedDate;

    @ElementCollection
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItem> items = new ArrayList<>();

    // Enum to represent the different states of the order within the SAGA
    public enum OrderStatus {
        PENDING,         // Initial state after creation
        PAYMENT_SUCCESS, // Payment processed
        PAYMENT_FAILED,  // Payment failed (will lead to CANCELLED)
        INVENTORY_RESERVED, // Inventory reserved
        INVENTORY_FAILED, // Inventory failed (will lead to CANCELLED)
        SHIPPING_ARRANGED, // Shipping arranged
        SHIPPING_FAILED,   // Shipping failed (will lead to CANCELLED)
        FULFILLED,       // All steps successful, order completed
        CANCELLED        // SAGA failed, order cancelled and compensated
    }

    @Embeddable // Indicates this class can be embedded in another entity
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        private UUID productId;
        private int quantity;
        private BigDecimal unitPrice;
    }
}
