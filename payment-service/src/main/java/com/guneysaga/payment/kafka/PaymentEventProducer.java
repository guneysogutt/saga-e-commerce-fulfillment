package com.guneysaga.payment.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guneysaga.common.events.PaymentFailedEvent;
import com.guneysaga.common.events.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private static final String PAYMENT_PROCESSED_TOPIC = "payment-processed-topic";
    private static final String PAYMENT_FAILED_TOPIC = "payment-failed-topic";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void PublishPaymentProcessedEvent(PaymentProcessedEvent event) {
        sendMessage(PAYMENT_PROCESSED_TOPIC, event.getOrderId().toString(), event);
    }

    public void PublishPaymentFailedEvent(PaymentFailedEvent event) {
        sendMessage(PAYMENT_FAILED_TOPIC, event.getOrderId().toString(), event);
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
