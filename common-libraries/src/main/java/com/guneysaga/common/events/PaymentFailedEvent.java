package com.guneysaga.common.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Event published when payment for an order fails
 * in the Payment Service. This triggers compensation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFailedEvent {
    private UUID orderId;
    private UUID paymentId; // Might be null if payment wasn't even initiated fully
    private UUID customerId;
    private BigDecimal amount;
    private String failureReason;
    private Instant timestamp;
}