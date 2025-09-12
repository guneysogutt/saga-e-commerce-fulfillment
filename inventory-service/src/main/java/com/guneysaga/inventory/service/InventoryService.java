package com.guneysaga.inventory.service;

import com.guneysaga.common.commands.ReleaseInventoryCommand;
import com.guneysaga.common.commands.ReserveInventoryCommand;
import com.guneysaga.common.dtos.InventoryItem;
import com.guneysaga.common.events.InventoryFailedEvent;
import com.guneysaga.common.events.InventoryReservedEvent;
import com.guneysaga.inventory.kafka.InventoryEventProducer;
import com.guneysaga.inventory.model.Inventory;
import com.guneysaga.inventory.repository.InventoryRepository;
import com.guneysaga.inventory.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryEventProducer inventoryEventProducer;

    @Transactional
    public void reserveProduct(ReserveInventoryCommand reserveInventoryCommand) {
        log.info("Inventory Service received ReserveInventoryCommand for Order ID: {}", reserveInventoryCommand.getOrderId());
        boolean success = true;
        String failureReason = "";

        // Get requested item list
        List<InventoryItem> list = reserveInventoryCommand.getItems();

        List<Inventory> itemsToBeReserved = new ArrayList<>();

        int quantity = 0;
        int availableQuantity = 0;

        for(InventoryItem item : list) {
            UUID productId = item.getProductId();
            quantity = item.getQuantity();

            Inventory inventory = inventoryRepository.findByProductId(productId);
            availableQuantity = inventory.getQuantity();

            if (availableQuantity < quantity) {
                failureReason = String.format("%s is not enough to reserve the product", inventory.getId());
                success = false;
                break;
            }
            inventory.setQuantity(availableQuantity - quantity);
            itemsToBeReserved.add(inventory);
        }

        if(success) {
            inventoryRepository.saveAll(itemsToBeReserved);
            InventoryReservedEvent inventoryReservedEvent = new InventoryReservedEvent(
                    reserveInventoryCommand.getOrderId(),
                    UUID.randomUUID(),
                    list,
                    Instant.now()
            );
            inventoryEventProducer.PublishInventoryReservedEvent(inventoryReservedEvent);
        } else{
            log.error(failureReason);

            InventoryFailedEvent inventoryFailedEvent = new InventoryFailedEvent(
                    reserveInventoryCommand.getOrderId(),
                    failureReason,
                    list,
                    Instant.now()
            );
            inventoryEventProducer.PublishInventoryFailedEvent(inventoryFailedEvent);
        }
    }

    @Transactional
    public void releaseProduct(ReleaseInventoryCommand releaseInventoryCommand) {
        log.info("Inventory Service received ReleaseInventoryCommand for Order ID: {}", releaseInventoryCommand.getOrderId());

        List<InventoryItem> itemsToBeReleased = releaseInventoryCommand.getItems();

        List<Inventory> itemsToBeSaved = new ArrayList<>();

        int quantity = 0;
        int availableQuantity = 0;

        for(InventoryItem item : itemsToBeReleased) {
            UUID productId = item.getProductId();
            quantity= item.getQuantity();

            Inventory inventory = inventoryRepository.findByProductId(productId);
            availableQuantity = inventory.getQuantity();

            inventory.setQuantity(availableQuantity + quantity);

            itemsToBeSaved.add(inventory);
        }

        inventoryRepository.saveAll(itemsToBeSaved);
    }
}
