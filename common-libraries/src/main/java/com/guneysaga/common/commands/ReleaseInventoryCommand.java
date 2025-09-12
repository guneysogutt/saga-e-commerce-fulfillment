package com.guneysaga.common.commands;

import com.guneysaga.common.dtos.InventoryItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Command sent by the Orchestrator to the Inventory Service to release reserved stock.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseInventoryCommand {

    public ReleaseInventoryCommand(UUID orderId) {
        this.orderId = orderId;
    }

    private UUID orderId;
    private List<InventoryItem> items; // Optional: specify which items to release
    private String reason; // E.g., "Order cancelled", "Payment failed"

}