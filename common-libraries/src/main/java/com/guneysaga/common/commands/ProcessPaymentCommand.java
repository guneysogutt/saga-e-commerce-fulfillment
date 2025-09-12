package com.guneysaga.common.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command sent by the Orchestrator to the Payment Service to process payment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessPaymentCommand {
    private UUID orderId;
    private UUID customerId;
    private BigDecimal amount;
}