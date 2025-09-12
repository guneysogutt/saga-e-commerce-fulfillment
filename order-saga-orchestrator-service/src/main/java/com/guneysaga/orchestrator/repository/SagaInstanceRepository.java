package com.guneysaga.orchestrator.repository;

import com.guneysaga.orchestrator.model.SagaInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SagaInstanceRepository extends JpaRepository<SagaInstance, UUID> {
    // CRUD methods are inherited

}
