package com.guneysaga.common.commands;

import com.guneysaga.common.dtos.InventoryItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Command sent by the Orchestrator to the Inventory Service to reserve stock.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReserveInventoryCommand {
    private UUID orderId;
    private List<InventoryItem> items;
}