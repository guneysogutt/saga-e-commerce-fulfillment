package com.guneysaga.common.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Command sent by the Orchestrator to the Shipping Service to cancel a shipment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancelShippingCommand {

    public CancelShippingCommand(UUID orderId) {
        this.orderId = orderId;
    }

    private UUID orderId;
    private UUID shipmentId; // Optional: if specific shipment ID is needed for cancellation
    private String reason; // E.g., "Order cancelled", "Inventory failed"
}