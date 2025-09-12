package com.guneysaga.payment.service;

import com.guneysaga.common.commands.CancelPaymentCommand;
import com.guneysaga.common.commands.ProcessPaymentCommand;
import com.guneysaga.common.events.PaymentFailedEvent;
import com.guneysaga.common.events.PaymentProcessedEvent;
import com.guneysaga.payment.kafka.PaymentEventProducer;
import com.guneysaga.payment.model.Payment;
import com.guneysaga.payment.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    // Simulate a failure condition: payment fails if amount is exactly 999.99
    private static final BigDecimal FAILURE_AMOUNT = new BigDecimal("999.99");

    @Transactional
    public void processPayment(ProcessPaymentCommand command) {
        log.info("Payment Service received ProcessPaymentCommand for Order ID: {} with amount: {}", command.getOrderId(), command.getAmount());

        // Check for idempotency: if payment for this order already processed/failed, skip
        Optional<Payment> existingPayment = paymentRepository.findByOrderId(command.getOrderId());
        if (existingPayment.isPresent()) {
            Payment payment = existingPayment.get();
            if (payment.getStatus() == Payment.PaymentStatus.PROCESSED || payment.getStatus() == Payment.PaymentStatus.FAILED) {
                log.warn("Payment for Order ID: {} already in status {}. Skipping processing to ensure idempotency.", command.getOrderId(), payment.getStatus());
                // Re-publish event to ensure orchestrator gets it if it was missed
                if (payment.getStatus() == Payment.PaymentStatus.PROCESSED) {
                    PaymentProcessedEvent paymentProcessedEvent = getPaymentProcessedEvent(payment, command);
                    paymentEventProducer.PublishPaymentProcessedEvent(paymentProcessedEvent);
                } else {
                    PaymentFailedEvent paymentFailedEvent = getPaymentFailedEvent(payment, command);
                    paymentEventProducer.PublishPaymentFailedEvent(paymentFailedEvent);
                }
                return;
            }
        }

        Payment payment = existingPayment.orElse(new Payment());
        payment.setOrderId(command.getOrderId());
        payment.setCustomerId(command.getCustomerId());
        payment.setAmount(command.getAmount());
        payment.setTransactionDate(Instant.now());
        payment.setLastUpdatedDate(Instant.now());
        payment.setStatus(Payment.PaymentStatus.PENDING); // Initial status
        paymentRepository.save(payment);
        log.info("Payment record created for Order ID: {} with status: {}", payment.getOrderId(), payment.getStatus());

        // Simulate payment gateway interaction and potential failure
        // Since I don't have a bank service, I run a scenario.
        if (command.getAmount().compareTo(FAILURE_AMOUNT) == 0) {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason("Simulated payment gateway rejection for amount " + FAILURE_AMOUNT);
            payment.setLastUpdatedDate(Instant.now());
            paymentRepository.save(payment);
            log.warn("Payment for Order ID: {} FAILED (simulated). Reason: {}", payment.getOrderId(), payment.getFailureReason());
            PaymentFailedEvent paymentFailedEvent = getPaymentFailedEvent(payment, command);
            paymentEventProducer.PublishPaymentFailedEvent(paymentFailedEvent);
        } else {
            payment.setStatus(Payment.PaymentStatus.PROCESSED);
            payment.setLastUpdatedDate(Instant.now());
            paymentRepository.save(payment);
            log.info("Payment for Order ID: {} PROCESSED successfully (simulated).", payment.getOrderId());
            PaymentProcessedEvent paymentProcessedEvent = getPaymentProcessedEvent(payment, command);
            paymentEventProducer.PublishPaymentProcessedEvent(paymentProcessedEvent);
        }
    }

    @Transactional
    public void refundPayment(CancelPaymentCommand command) {
        log.warn("Payment Service received CancelPaymentCommand for Order ID: {} with reason: {}", command.getOrderId(), command.getReason());

        Optional<Payment> optionalPayment = paymentRepository.findByOrderId(command.getOrderId());
        if (optionalPayment.isEmpty()) {
            log.warn("Payment record not found for Order ID: {}. Cannot refund.", command.getOrderId());
            // Future Work: Publish PaymentRefundFailedEvent
            return;
        }

        Payment payment = optionalPayment.get();

        // Check idempotency: already refunded or failed initially?
        if (payment.getStatus() == Payment.PaymentStatus.REFUNDED || payment.getStatus() == Payment.PaymentStatus.FAILED) {
            log.warn("Payment for Order ID: {} is already in status {}. Skipping refund.", command.getOrderId(), payment.getStatus());
            return;
        }

        // Simulate refund processing
        payment.setStatus(Payment.PaymentStatus.REFUND_REQUESTED);
        payment.setFailureReason(command.getReason()); // Use reason for compensation
        payment.setLastUpdatedDate(Instant.now());
        paymentRepository.save(payment);
        log.info("Payment for Order ID: {} set to REFUND_REQUESTED (simulated).", payment.getOrderId());

        // Future Work: If refund fails, need to publish PaymentRefundFailedEvent

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        payment.setLastUpdatedDate(Instant.now());
        paymentRepository.save(payment);
        log.warn("Payment for Order ID: {} REFUNDED successfully (simulated).", payment.getOrderId());
    }

    private PaymentProcessedEvent getPaymentProcessedEvent(Payment payment, ProcessPaymentCommand command) {
        PaymentProcessedEvent event = new PaymentProcessedEvent();
        event.setOrderId(command.getOrderId());
        event.setAmount(command.getAmount());
        event.setPaymentId(payment.getId());
        return event;
    }
    private PaymentFailedEvent getPaymentFailedEvent(Payment payment, ProcessPaymentCommand command) {
        PaymentFailedEvent event = new PaymentFailedEvent();
        event.setOrderId(command.getOrderId());
        event.setAmount(command.getAmount());
        event.setPaymentId(payment.getId());
        event.setFailureReason(payment.getFailureReason());
        return event;
    }
}
