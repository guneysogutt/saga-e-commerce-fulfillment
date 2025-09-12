package com.guneysaga.inventory.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guneysaga.common.commands.ReleaseInventoryCommand;
import com.guneysaga.common.commands.ReserveInventoryCommand;
import com.guneysaga.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryCommandConsumer {

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics="reserve-inventory-topic",groupId = "inventory-service-group",containerFactory = "kafkaListenerContainerFactory")
    public void reserveInventory(String message){
        try {
            ReserveInventoryCommand command = objectMapper.readValue(message, ReserveInventoryCommand.class);
            log.info("Received ReserveInventoryCommand command {}",command);
            inventoryService.reserveProduct(command);
        } catch (Exception e){
            log.error("Error processing ReserveInventoryCommand: {}", message, e);
        }
    }

    @KafkaListener(topics="release-inventory-topic",groupId = "inventory-service-group",containerFactory = "kafkaListenerContainerFactory")
    public void releaseInventory(String message){
        try {
            ReleaseInventoryCommand command = objectMapper.readValue(message, ReleaseInventoryCommand.class);
            log.info("Received ReleaseInventoryCommand command {}",command);
            inventoryService.releaseProduct(command);
        } catch (Exception e){
            log.error("Error processing ReleaseInventoryCommand: {}", message, e);
        }
    }
}
