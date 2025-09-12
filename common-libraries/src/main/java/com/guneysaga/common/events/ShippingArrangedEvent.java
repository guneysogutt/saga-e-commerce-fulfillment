package com.guneysaga.common.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Event published when shipping for an order is successfully arranged
 * by the Shipping Service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingArrangedEvent {
    private UUID orderId;
    private UUID shipmentId;
    private String trackingNumber;
    private String shippingAddress;
    private Instant estimatedDeliveryDate; // Could be Instant or LocalDate
    private Instant timestamp;
}