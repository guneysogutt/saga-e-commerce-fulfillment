package com.guneysaga.payment.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guneysaga.common.commands.CancelPaymentCommand;
import com.guneysaga.common.commands.ProcessPaymentCommand;
import com.guneysaga.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentCommandConsumer {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "process-payment-topic", groupId = "payment_service_group", containerFactory = "kafkaListenerContainerFactory")
    public void processPayment(String message){
        try {
            ProcessPaymentCommand command = objectMapper.readValue(message, ProcessPaymentCommand.class);
            log.info("Orchestrator received ProcessPaymentCommand for Order ID: {}", command.getOrderId());
            paymentService.processPayment(command);
        } catch (Exception e) {
            log.error("Error processing ProcessPaymentCommand: {}", message, e);
        }
    }

    @KafkaListener(topics = "cancel-payment-topic", groupId = "payment_service_group", containerFactory = "kafkaListenerContainerFactory")
    public void cancelPayment(String message){
        try{
            CancelPaymentCommand command = objectMapper.readValue(message, CancelPaymentCommand.class);
            log.info("Orchestrator received CancelPaymentCommand: {}", command);
            paymentService.refundPayment(command);
        } catch (Exception e){
            log.error("Error processing CancelPaymentCommand: {}", message, e);
        }
    }
}
