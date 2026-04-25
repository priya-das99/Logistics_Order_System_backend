package com.logistics.order.model;

import java.util.List;
import java.util.Map;

/**
 * Enum representing the lifecycle states of an order.
 * 
 * Lifecycle Flow:
 * CREATED → PICKED_UP → IN_TRANSIT → OUT_FOR_DELIVERY → DELIVERED
 *                ↓           ↓              ↓
 *            CANCELLED   CANCELLED      CANCELLED
 */
public enum OrderStatus {
    CREATED,
    PICKED_UP,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED;
    
    /**
     * Defines valid state transitions.
     * This map enforces business rules - you can only transition to allowed states.
     */
    private static final Map<OrderStatus, List<OrderStatus>> VALID_TRANSITIONS = Map.of(
        CREATED, List.of(PICKED_UP, CANCELLED),
        PICKED_UP, List.of(IN_TRANSIT, CANCELLED),
        IN_TRANSIT, List.of(OUT_FOR_DELIVERY, CANCELLED),
        OUT_FOR_DELIVERY, List.of(DELIVERED, CANCELLED),
        DELIVERED, List.of(),  // Terminal state - no further transitions
        CANCELLED, List.of()   // Terminal state - no further transitions
    );
    
    /**
     * Checks if transition from current status to new status is valid.
     * 
     * @param newStatus The status to transition to
     * @return true if transition is allowed, false otherwise
     * 
     * Example:
     * - CREATED.canTransitionTo(PICKED_UP) → true
     * - DELIVERED.canTransitionTo(PICKED_UP) → false
     */
    public boolean canTransitionTo(OrderStatus newStatus) {
        return VALID_TRANSITIONS.get(this).contains(newStatus);
    }
}
