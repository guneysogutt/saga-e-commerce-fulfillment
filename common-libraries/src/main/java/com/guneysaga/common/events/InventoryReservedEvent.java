package com.guneysaga.common.events;

import com.guneysaga.common.dtos.InventoryItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Event published when inventory for an order is successfully reserved
 * by the Inventory Service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReservedEvent {
    private UUID orderId;
    private UUID inventoryReservationId;
    private List<InventoryItem> reservedItems;
    private Instant timestamp;
}