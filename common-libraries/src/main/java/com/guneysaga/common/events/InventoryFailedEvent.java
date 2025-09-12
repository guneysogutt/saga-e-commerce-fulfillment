package com.guneysaga.common.events;

import com.guneysaga.common.dtos.InventoryItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Event published when inventory reservation for an order fails
 * in the Inventory Service. This triggers compensation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryFailedEvent {
    private UUID orderId;
    private String failureReason;
    private List<InventoryItem> requestedItems; // Useful for debugging
    private Instant timestamp;
}