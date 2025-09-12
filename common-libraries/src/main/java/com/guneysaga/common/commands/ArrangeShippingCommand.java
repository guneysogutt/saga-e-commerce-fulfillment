package com.guneysaga.common.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Command sent by the Orchestrator to the Shipping Service to arrange shipment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArrangeShippingCommand {
    private UUID orderId;
    private String shippingAddress;
    private List<ShippingItem> items; // Items to be shipped

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShippingItem {
        private UUID productId;
        private int quantity;
    }
}