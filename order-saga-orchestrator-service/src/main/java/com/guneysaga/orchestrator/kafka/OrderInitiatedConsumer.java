package com.guneysaga.orchestrator.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guneysaga.common.events.OrderInitiatedEvent;
import com.guneysaga.orchestrator.service.OrderSagaManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderInitiatedConsumer {

    private final OrderSagaManager sagaManager;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order-initiated-topic", groupId = "orchestrator_group", containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderInitiated(String message) {
        try {
            OrderInitiatedEvent event = objectMapper.readValue(message, OrderInitiatedEvent.class);
            log.info("Orchestrator received OrderInitiatedEvent for Order ID: {}", event.getOrderId());
            sagaManager.startSaga(event);
        } catch (Exception e) {
            log.error("Error processing OrderInitiatedEvent: {}", message, e);
            // Implement robust error handling (DLQ, retries)
        }
    }
}