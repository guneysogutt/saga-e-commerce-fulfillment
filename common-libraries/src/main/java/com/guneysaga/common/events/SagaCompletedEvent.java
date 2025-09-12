package com.guneysaga.common.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.management.ConstructorParameters;
import java.time.Instant;
import java.util.UUID;

/**
 * Event published by the Orchestrator to notify the initiating service (Order Service)
 * about the final outcome of a SAGA.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SagaCompletedEvent {

    public SagaCompletedEvent(UUID orderId, SagaStatus status) {
        this.orderId = orderId;
        this.status = status;
    }

    private UUID orderId;
    private SagaStatus status; // SUCCESS or FAILED
    private String failureReason; // Optional reason if SAGA failed
    private Instant timestamp;

    public enum SagaStatus {
        SUCCESS,
        FAILED
    }
}