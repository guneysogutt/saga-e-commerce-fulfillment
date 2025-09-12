package com.guneysaga.orchestrator.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guneysaga.common.events.OrderCancelledEvent;
import com.guneysaga.orchestrator.service.OrderSagaManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCancelledConsumer {

    private final OrderSagaManager sagaManager;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order-cancellation-topic", groupId = "orchestrator_group", containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderCancelled(String message) {
        try {
            OrderCancelledEvent event = objectMapper.readValue(message, OrderCancelledEvent.class);
            log.warn("Orchestrator received OrderCancelledEvent (user initiated) for Order ID: {}", event.getOrderId());
            sagaManager.handleUserCancellation(event);
        } catch (Exception e) {
            log.error("Error processing OrderCancelledEvent: {}", message, e);
        }
    }
}