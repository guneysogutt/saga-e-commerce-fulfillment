package com.guneysaga.common.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Event published by Order Service when an order is first created,
 * initiating the SAGA workflow via the Orchestrator.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderInitiatedEvent {
    private UUID orderId;
    private UUID customerId;
    private BigDecimal totalAmount;
    private List<OrderItem> items;
    private Instant timestamp;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        private UUID productId;
        private int quantity;
        private BigDecimal unitPrice;
    }
}