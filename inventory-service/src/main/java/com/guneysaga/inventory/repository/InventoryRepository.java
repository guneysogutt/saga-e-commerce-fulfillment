package com.guneysaga.inventory.repository;

import com.guneysaga.inventory.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {
    Inventory findByProductId(UUID productId);
}
