# Microservice Saga Orchestrator: An E-Commerce Example

This project is a practical implementation of the Saga Design Pattern using the Orchestration approach to manage distributed transactions across multiple microservices. It simulates a typical e-commerce order processing flow, ensuring data consistency even when failures occur.

The core of the system is the `saga-orchestrator-service`, which directs the flow of operations by sending commands to other services and reacting to their replies.

---

## Core Concepts

**Saga Pattern:** A sequence of local transactions where each transaction updates data within a single service. The first transaction is initiated by an external request, and every subsequent step is triggered by the completion of the previous one.

**Orchestration:** A central service (the Orchestrator) is responsible for telling the participant services what to do. It manages the entire sequence of steps and handles the compensation logic for failures.

**Compensation:** The logic to reverse or counteract a transaction that has already been successfully completed. If a step in the saga fails, the orchestrator executes compensation actions for all preceding completed steps.

---

## Architecture and Workflow

The system consists of several microservices that communicate asynchronously via Apache Kafka.

```mermaid
graph TD
    subgraph System Boundary
        A[Client] -->|"1. Create Order (REST)"| B(Order Service);
        B -->|"2. OrderInitiatedEvent"| K([Kafka]);
        K -->|"3. OrderInitiatedEvent"| C(Orchestrator);
        C -->|"4. ProcessPaymentCommand"| K;
        K -->|"5. ProcessPaymentCommand"| D(Payment Service);
        D -->|"6. PaymentProcessedEvent"| K;
        K -->|"7. PaymentProcessedEvent"| C;
        C -->|"8. ReserveInventoryCommand"| K;
        K -->|"9. ReserveInventoryCommand"| E(Inventory Service);
        E -->|"10. InventoryReservedEvent"| K;
        K -->|"11. InventoryReservedEvent"| C;
        C -->|"12. ArrangeShippingCommand"| K;
        K -->|"13. ArrangeShippingCommand"| F(Shipping Service);
        F -->|"14. ShippingArrangedEvent"| K;
        K -->|"15. ShippingArrangedEvent"| C;
        C -->|"16. SagaCompletedEvent"| K;
        K -->|"17. SagaCompletedEvent"| B;
    end

    style C fill:#f9f,stroke:#333,stroke-width:2px
```

### Happy Path (Successful Order)

1.  **Order Service**: A user creates an order, and the service publishes an `OrderInitiatedEvent`.
2.  **Orchestrator**: Consumes the event, creates a new saga instance, and sends a `ProcessPaymentCommand`.
3.  **Payment Service**: Processes the payment and publishes a `PaymentProcessedEvent`.
4.  **Orchestrator**: Consumes the payment success event and sends a `ReserveInventoryCommand`.
5.  **Inventory Service**: Reserves the items from stock and publishes an `InventoryReservedEvent`.
6.  **Orchestrator**: Consumes the inventory success event and sends an `ArrangeShippingCommand`.
7.  **Shipping Service**: Arranges for the package to be shipped and publishes a `ShippingArrangedEvent`.
8.  **Orchestrator**: Consumes the shipping success event, marks the saga as **COMPLETED_SUCCESS**, and publishes a final `SagaCompletedEvent`.
9.  **Order Service**: Consumes the final event and updates the order status to "Completed".

---
### Failure & Compensation Path (e.g., Inventory Fails)

1.  Steps 1-4 proceed as described in the happy path.
2.  **Inventory Service**: **Fails** to reserve an item (e.g., out of stock) and publishes an `InventoryFailedEvent`.
3.  **Orchestrator**: Consumes the failure event and marks the saga as **COMPENSATING**.
4.  It initiates **compensation** for all previously completed steps in reverse order. In this case, it sends a `CancelPaymentCommand`.
5.  **Payment Service**: Consumes the command and **refunds** the payment.
6.  **Orchestrator**: Marks the saga as **COMPLETED_FAILED** and publishes a `SagaCompletedEvent` with a failure status.
7.  **Order Service**: Consumes the final event and updates the order status to "Failed".
