package com.guneysaga.inventory.repository;

import com.guneysaga.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
}
