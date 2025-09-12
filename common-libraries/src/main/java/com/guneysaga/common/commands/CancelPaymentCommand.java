package com.guneysaga.common.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Command sent by the Orchestrator to the Payment Service to cancel/refund a payment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancelPaymentCommand {

    public CancelPaymentCommand(UUID orderId) {
        this.orderId = orderId;
    }

    private UUID orderId;
    private UUID paymentId;
    private String reason; // E.g., "Inventory unavailable", "Shipping failed"
}