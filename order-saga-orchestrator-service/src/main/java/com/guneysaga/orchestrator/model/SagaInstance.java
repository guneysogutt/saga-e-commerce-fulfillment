package com.guneysaga.orchestrator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "saga_instances")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SagaInstance {

    @Id
    private UUID orderId; // Using orderId as the primary key for the saga instance

    @Enumerated(EnumType.STRING)
    private SagaStatus status; // Current status of the overall SAGA

    @Enumerated(EnumType.STRING)
    private SagaStep currentStep; // What step the SAGA is currently at or last completed

    private Instant createdAt;
    private Instant lastUpdatedAt;
    private String failureReason; // To store why a SAGA failed

    // You can add more fields here to store data needed for later steps or compensation:
    // For example, paymentId, inventoryReservationId, shipmentId from successful replies.
    // private UUID paymentId;
    // private UUID inventoryReservationId;
    // private UUID shipmentId;

    public enum SagaStatus {
        STARTED,            // SAGA has just begun
        IN_PROGRESS,        // SAGA is moving forward
        COMPLETED_SUCCESS,  // All steps completed successfully
        COMPLETED_FAILED,   // SAGA failed, compensation might have occurred or is impossible
        COMPENSATING        // SAGA is currently performing compensation steps
    }

    public enum SagaStep {
        ORDER_INITIATED,             // Initial step received
        PAYMENT_REQUESTED,           // Command sent to Payment Service
        PAYMENT_COMPLETED,           // Payment processed successfully
        PAYMENT_FAILED,              // Payment failed
        INVENTORY_REQUESTED,         // Command sent to Inventory Service
        INVENTORY_COMPLETED,         // Inventory reserved successfully
        INVENTORY_FAILED,            // Inventory reservation failed
        SHIPPING_REQUESTED,          // Command sent to Shipping Service
        SHIPPING_COMPLETED,          // Shipping arranged successfully
        SHIPPING_FAILED,             // Shipping arrangement failed
        SAGA_COMPLETED_SUCCESS,      // All forward steps done
        SAGA_COMPLETED_FAILED_COMPENSATED, // Saga failed and compensation completed
        SAGA_COMPLETED_FAILED_NO_COMPENSATION // Saga failed, no compensation needed or possible
    }
}