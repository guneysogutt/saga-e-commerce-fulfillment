package com.guneysaga.orchestrator.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guneysaga.common.events.PaymentFailedEvent;
import com.guneysaga.common.events.PaymentProcessedEvent;
import com.guneysaga.orchestrator.service.OrderSagaManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentReplyConsumer {

    private final OrderSagaManager sagaManager;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "payment-processed-topic", groupId = "orchestrator_group", containerFactory = "kafkaListenerContainerFactory")
    public void handlePaymentProcessed(String message) {
        try {
            PaymentProcessedEvent event = objectMapper.readValue(message, PaymentProcessedEvent.class);
            sagaManager.handlePaymentReply(event);
        } catch (Exception e) {
            log.error("Error processing message from payment-processed-topic: {}", message, e);
        }
    }

    @KafkaListener(topics = "payment-failed-topic", groupId = "orchestrator_group", containerFactory = "kafkaListenerContainerFactory")
    public void handlePaymentFailed(String message) {
        try {
            PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
            sagaManager.handlePaymentFailedReply(event);
        } catch (Exception e) {
            log.error("Error processing message from payment-failed-topic: {}", message, e);
        }
    }
}