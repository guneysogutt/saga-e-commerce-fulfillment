package com.guneysaga.common.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Event published when shipping arrangement for an order fails
 * in the Shipping Service. This triggers compensation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingFailedEvent {
    private UUID orderId;
    private UUID shipmentId; // Might be null if shipment wasn't fully created
    private String failureReason;
    private Instant timestamp;
}