package com.guneysaga.orchestrator.service;

import com.guneysaga.common.commands.*;
import com.guneysaga.common.dtos.InventoryItem;
import com.guneysaga.common.events.*;
import com.guneysaga.orchestrator.kafka.CommandProducer;
import com.guneysaga.orchestrator.model.SagaInstance;
import com.guneysaga.orchestrator.repository.SagaInstanceRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderSagaManager {

    private final SagaInstanceRepository sagaInstanceRepository;
    private final CommandProducer commandProducer;

    @Transactional
    public void startSaga(OrderInitiatedEvent event) {
        log.info("Orchestrator received OrderInitiatedEvent for Order ID: {}", event.getOrderId());

        if (sagaInstanceRepository.existsById(event.getOrderId())) {
            log.warn("Saga for Order ID: {} already exists. Skipping initiation.", event.getOrderId());
            return;
        }

        SagaInstance saga = new SagaInstance();
        saga.setOrderId(event.getOrderId());
        saga.setStatus(SagaInstance.SagaStatus.IN_PROGRESS);
        saga.setCurrentStep(SagaInstance.SagaStep.PAYMENT_REQUESTED); // Set next expected step
        saga.setCreatedAt(Instant.now());
        saga.setLastUpdatedAt(Instant.now());

        ProcessPaymentCommand command = new ProcessPaymentCommand(
                event.getOrderId(),
                event.getCustomerId(),
                event.getTotalAmount()
        );
        commandProducer.sendProcessPaymentCommand(command);

        sagaInstanceRepository.save(saga);
        log.info("Saga instance created and ProcessPaymentCommand sent for Order ID: {}. Saga step: {}", event.getOrderId(), saga.getCurrentStep());
    }

    @Transactional
    public void handlePaymentReply(PaymentProcessedEvent event) {
        processStep(event.getOrderId(), SagaInstance.SagaStep.PAYMENT_REQUESTED, saga -> {
            saga.setCurrentStep(SagaInstance.SagaStep.INVENTORY_REQUESTED);

            // This data should ideally be part of the SagaInstance model, fetched from the OrderInitiatedEvent
            ReserveInventoryCommand command = new ReserveInventoryCommand(
                    event.getOrderId(),
                    // FIXME: Replace hardcoded dummy items with actual order items
                    List.of(new InventoryItem(UUID.randomUUID(), 1))
            );
            commandProducer.sendReserveInventoryCommand(command);
            log.info("Sent ReserveInventoryCommand for Order ID: {}. Saga step: {}", event.getOrderId(), saga.getCurrentStep());
        });
    }

    @Transactional
    public void handlePaymentFailedReply(PaymentFailedEvent event) {
        findAndValidateSaga(event.getOrderId(), saga -> {
            saga.setCurrentStep(SagaInstance.SagaStep.PAYMENT_FAILED);
            // No compensation needed as it's the first step
            finalizeSagaAsFailed(saga, "Payment failed: " + event.getFailureReason());
        });
    }

    @Transactional
    public void handleInventoryReply(InventoryReservedEvent event) {
        processStep(event.getOrderId(), SagaInstance.SagaStep.INVENTORY_REQUESTED, saga -> {
            saga.setCurrentStep(SagaInstance.SagaStep.SHIPPING_REQUESTED);

            ArrangeShippingCommand command = new ArrangeShippingCommand(
                    event.getOrderId(),
                    // FIXME: Shipping details should come from the SagaInstance model
                    "123 Main St, Anytown",
                    event.getReservedItems().stream()
                            .map(item -> new ArrangeShippingCommand.ShippingItem(item.getProductId(), item.getQuantity()))
                            .collect(Collectors.toList())
            );
            commandProducer.sendArrangeShippingCommand(command);
            log.info("Sent ArrangeShippingCommand for Order ID: {}. Saga step: {}", event.getOrderId(), saga.getCurrentStep());
        });
    }

    @Transactional
    public void handleInventoryFailedReply(InventoryFailedEvent event) {
        findAndValidateSaga(event.getOrderId(), saga -> {
            saga.setCurrentStep(SagaInstance.SagaStep.INVENTORY_FAILED);
            initiateCompensation(saga, "Inventory failed: " + event.getFailureReason());
        });
    }

    @Transactional
    public void handleShippingReply(ShippingArrangedEvent event) {
        processStep(event.getOrderId(), SagaInstance.SagaStep.SHIPPING_REQUESTED, saga -> {
            saga.setCurrentStep(SagaInstance.SagaStep.SHIPPING_COMPLETED);
            saga.setStatus(SagaInstance.SagaStatus.COMPLETED_SUCCESS);
            log.info("Saga for Order ID: {} successfully completed. Status: {}", event.getOrderId(), saga.getStatus());
            commandProducer.sendSagaCompletedEvent(new SagaCompletedEvent(event.getOrderId(), SagaCompletedEvent.SagaStatus.SUCCESS));
            log.info("Published SagaCompletedEvent (SUCCESS) for Order ID: {}", event.getOrderId());
        });
    }

    @Transactional
    public void handleShippingFailedReply(ShippingFailedEvent event) {
        findAndValidateSaga(event.getOrderId(), saga -> {
            saga.setCurrentStep(SagaInstance.SagaStep.SHIPPING_FAILED);
            initiateCompensation(saga, "Shipping failed: " + event.getFailureReason());
        });
    }

    @Transactional
    public void handleUserCancellation(OrderCancelledEvent event) {
        log.warn("Orchestrator received OrderCancelledEvent (user initiated) for Order ID: {}", event.getOrderId());
        findAndValidateSaga(event.getOrderId(), saga -> {
            initiateCompensation(saga, "User initiated cancellation: " + event.getCancellationReason());
        });
    }

    // =================================================================================
    // HELPER METHODS
    // =================================================================================

    /**
     * Finds a saga instance and applies a processing function if it's in the correct state.
     */
    private void processStep(UUID orderId, SagaInstance.SagaStep expectedStep, Consumer<SagaInstance> stepProcessor) {
        Optional<SagaInstance> optionalSaga = sagaInstanceRepository.findById(orderId);

        if (optionalSaga.isEmpty()) {
            log.warn("Saga instance not found for Order ID: {}. Ignoring event.", orderId);
            return;
        }

        SagaInstance saga = optionalSaga.get();
        if (saga.getStatus() != SagaInstance.SagaStatus.IN_PROGRESS || saga.getCurrentStep() != expectedStep) {
            log.warn("Received event for Order ID: {} at unexpected state. Current Step: {}, Expected Step: {}. Skipping.",
                    orderId, saga.getCurrentStep(), expectedStep);
            return;
        }

        // Process the current step
        stepProcessor.accept(saga);

        saga.setLastUpdatedAt(Instant.now());
        sagaInstanceRepository.save(saga);
    }

    /**
     * Finds a saga instance and applies a failure handling function.
     */
    private void findAndValidateSaga(UUID orderId, Consumer<SagaInstance> failureProcessor) {
        Optional<SagaInstance> optionalSaga = sagaInstanceRepository.findById(orderId);

        if (optionalSaga.isEmpty()) {
            log.warn("Saga instance not found for Order ID: {}. Ignoring failure event.", orderId);
            return;
        }

        SagaInstance saga = optionalSaga.get();
        if (saga.getStatus() == SagaInstance.SagaStatus.COMPLETED_SUCCESS || saga.getStatus() == SagaInstance.SagaStatus.COMPLETED_FAILED) {
            log.warn("Saga for Order ID: {} already completed. Ignoring failure event.", orderId);
            return;
        }

        failureProcessor.accept(saga);
    }

    /**
     * Initiates and executes the compensation (rollback) process.
     */
    private void initiateCompensation(SagaInstance saga, String reason) {
        log.warn("Saga for Order ID: {} failed. Initiating compensation. Reason: {}", saga.getOrderId(), reason);
        saga.setStatus(SagaInstance.SagaStatus.COMPENSATING);

        // Send compensation commands in reverse order of completion
        // The ordinal check works well here to see how far the saga progressed
        if (saga.getCurrentStep().ordinal() >= SagaInstance.SagaStep.SHIPPING_COMPLETED.ordinal()) {
            commandProducer.sendCancelShippingCommand(new CancelShippingCommand(saga.getOrderId()));
            log.info("Sent CancelShippingCommand for Order ID: {}", saga.getOrderId());
        }
        if (saga.getCurrentStep().ordinal() >= SagaInstance.SagaStep.INVENTORY_COMPLETED.ordinal()) {
            commandProducer.sendReleaseInventoryCommand(new ReleaseInventoryCommand(saga.getOrderId()));
            log.info("Sent ReleaseInventoryCommand for Order ID: {}", saga.getOrderId());
        }
        if (saga.getCurrentStep().ordinal() >= SagaInstance.SagaStep.PAYMENT_COMPLETED.ordinal()) {
            commandProducer.sendCancelPaymentCommand(new CancelPaymentCommand(saga.getOrderId()));
            log.info("Sent CancelPaymentCommand for Order ID: {}", saga.getOrderId());
        }

        finalizeSagaAsFailed(saga, reason);
    }

    /**
     * Sets the final failed state for the saga and notifies other services.
     */
    private void finalizeSagaAsFailed(SagaInstance saga, String reason) {
        saga.setStatus(SagaInstance.SagaStatus.COMPLETED_FAILED);
        saga.setFailureReason(reason);
        saga.setLastUpdatedAt(Instant.now());
        sagaInstanceRepository.save(saga);
        log.info("Saga for Order ID: {} compensation finished. Final status: {}", saga.getOrderId(), saga.getStatus());

        commandProducer.sendSagaCompletedEvent(new SagaCompletedEvent(saga.getOrderId(), SagaCompletedEvent.SagaStatus.FAILED));
        log.info("Published SagaCompletedEvent (FAILED) for Order ID: {}", saga.getOrderId());
    }
}