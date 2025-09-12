package com.guneysaga.orchestrator.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guneysaga.common.events.InventoryFailedEvent;
import com.guneysaga.common.events.InventoryReservedEvent;
import com.guneysaga.orchestrator.service.OrderSagaManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryReplyConsumer {

    private final OrderSagaManager sagaManager;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "inventory-reserved-topic", groupId = "orchestrator_group", containerFactory = "kafkaListenerContainerFactory")
    public void handlePaymentProcessed(String message) {
        try {
             InventoryReservedEvent event = objectMapper.readValue(message, InventoryReservedEvent.class);
            sagaManager.handleInventoryReply(event);
        } catch (Exception e) {
            log.error("Error processing message from inventory-reserved-topic: {}", message, e);
        }
    }

    @KafkaListener(topics = "inventory-failed-topic", groupId = "orchestrator_group", containerFactory = "kafkaListenerContainerFactory")
    public void handlePaymentFailed(String message) {
        try {
            InventoryFailedEvent event = objectMapper.readValue(message, InventoryFailedEvent.class);
            sagaManager.handleInventoryFailedReply(event);
        } catch (Exception e) {
            log.error("Error processing message from inventory-failed-topic: {}", message, e);
        }
    }
}
