package com.guneysaga.orchestrator.kafka;

import com.guneysaga.common.commands.*;
import com.guneysaga.common.events.SagaCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CommandProducer {

    // Command Topics
    private static final String CANCEL_PAYMENT_TOPIC = "cancel-payment-topic";
    private static final String PROCESS_PAYMENT_TOPIC = "process-payment-topic";
    private static final String INVENTORY_COMMANDS_TOPIC = "inventory-commands-topic";
    private static final String SHIPPING_COMMANDS_TOPIC = "shipping-commands-topic";

    // Final Event Topic
    private static final String SAGA_COMPLETED_TOPIC = "saga-completed-topic";

    private final KafkaTemplate<String, String> kafkaTemplate;


    private void sendMessage(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key,  payload.toString())
                .whenCompleteAsync((result, ex) -> {
                    if (ex == null) {
                        log.info("Sent message to topic: {} with key: {} and payload: {}", topic, key, payload.getClass().getSimpleName());
                    } else {
                        log.error("Failed to send message to topic: {} with key: {}", topic, key, ex);
                    }
                });
    }

    public void sendProcessPaymentCommand(ProcessPaymentCommand command) {
        sendMessage(PROCESS_PAYMENT_TOPIC, command.getOrderId().toString(), command);
    }

    public void sendCancelPaymentCommand(CancelPaymentCommand command) {
        sendMessage(CANCEL_PAYMENT_TOPIC, command.getOrderId().toString(), command); // Same topic, different command type
    }

    public void sendReserveInventoryCommand(ReserveInventoryCommand command) {
        sendMessage(INVENTORY_COMMANDS_TOPIC, command.getOrderId().toString(), command);
    }

    public void sendReleaseInventoryCommand(ReleaseInventoryCommand command) {
        sendMessage(INVENTORY_COMMANDS_TOPIC, command.getOrderId().toString(), command);
    }

    public void sendArrangeShippingCommand(ArrangeShippingCommand command) {
        sendMessage(SHIPPING_COMMANDS_TOPIC, command.getOrderId().toString(), command);
    }

    public void sendCancelShippingCommand(CancelShippingCommand command) {
        sendMessage(SHIPPING_COMMANDS_TOPIC, command.getOrderId().toString(), command);
    }

    public void sendSagaCompletedEvent(SagaCompletedEvent event) {
        sendMessage(SAGA_COMPLETED_TOPIC, event.getOrderId().toString(), event);
    }
}
