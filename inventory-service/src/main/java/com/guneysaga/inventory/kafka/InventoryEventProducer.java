package com.guneysaga.inventory.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guneysaga.common.events.InventoryFailedEvent;
import com.guneysaga.common.events.InventoryReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryEventProducer {

    private static final String INVENTORY_RESERVED_TOPIC = "inventory-reserved-topic";
    private static final String INVENTORY_FAILED_TOPIC = "inventory-failed-topic";
    ObjectMapper objectMapper = new ObjectMapper();
    KafkaTemplate<String, String> kafkaTemplate;

    public void PublishInventoryReservedEvent(InventoryReservedEvent event) {
        sendMessage(INVENTORY_RESERVED_TOPIC, event.getOrderId().toString(), event);
    }

    public void PublishInventoryFailedEvent(InventoryFailedEvent event) {
        sendMessage(INVENTORY_FAILED_TOPIC, event.getOrderId().toString(), event);
    }

    private void sendMessage(String topic, String key, Object payload) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(topic, key, jsonPayload)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Sent reply message to topic: {} with key: {} and payload type: {}", topic, key, payload.getClass().getSimpleName());
                        } else {
                            log.error("Failed to send reply message to topic: {} with key: {}", topic, key, ex);
                        }
                    });
        } catch (JsonProcessingException e) {
            log.error("Error serializing payload for topic {}: {}", topic, e.getMessage(), e);
        }
    }
}
