package com.guneysaga.payment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name = "payments")
@AllArgsConstructor
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id; // Primary key for the payment record

    private UUID orderId; // Corresponds to the order in Order Service
    private UUID customerId;
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status; // State of this specific payment record

    private Instant transactionDate;
    private Instant lastUpdatedDate;
    private String failureReason; // Reason for payment failure or refund

    public enum PaymentStatus {
        PENDING,     // Payment initiated
        PROCESSED,   // Payment successful
        FAILED,      // Payment failed
        REFUND_REQUESTED, // Compensation initiated
        REFUNDED     // Compensation completed
    }
}
