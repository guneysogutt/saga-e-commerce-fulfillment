package com.guneysaga.order.kafka;

import com.guneysaga.common.events.OrderCancelledEvent;
import com.guneysaga.common.events.OrderInitiatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private static final String ORDER_CREATED_TOPIC = "order-initiated-topic";
    private static final String ORDER_CANCELLED_TOPIC = "order-cancellation-topic";
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void publishOrderInitiatedEvent(OrderInitiatedEvent event) {
        kafkaTemplate.send(ORDER_CREATED_TOPIC, event.getOrderId().toString(), String.valueOf(event))
                .whenCompleteAsync((result, ex) -> {
                    if (ex == null) {
                        log.info("Successfully sent OrderInitiatedEvent for order ID: {} to topic: {}", event.getOrderId(), ORDER_CREATED_TOPIC);
                    } else {
                        log.error("Failed to send OrderInitiatedEvent for order ID: {} to topic: {}", event.getOrderId(), ORDER_CREATED_TOPIC, ex);
                    }
                });

    }

    public void publishOrderCancelledEvent(OrderCancelledEvent event) {
        kafkaTemplate.send(ORDER_CANCELLED_TOPIC, event.getOrderId().toString(), String.valueOf(event))
                .whenCompleteAsync((result, ex) -> {
                    if (ex == null) {
                        log.info("Successfully sent OrderCancelledEvent for order ID: {} to topic: {}", event.getOrderId(), ORDER_CANCELLED_TOPIC);
                    } else {
                        log.error("Failed to send OrderCancelledEvent for order ID: {} to topic: {}", event.getOrderId(), ORDER_CANCELLED_TOPIC, ex);
                    }
                });
    }
}


