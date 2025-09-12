package com.guneysaga.common.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Event published when an order is cancelled (either by user or due to SAGA failure),
 * triggering compensation steps in other services involved in the SAGA.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancelledEvent {
    private UUID orderId;
    private String cancellationReason; // E.g., "PaymentFailed", "InventoryUnavailable", "CustomerRequest"
    private Instant timestamp;
}