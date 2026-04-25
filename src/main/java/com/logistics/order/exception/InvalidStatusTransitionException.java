package com.logistics.order.exception;

import com.logistics.order.model.OrderStatus;

/**
 * Exception thrown when an invalid status transition is attempted.
 * 
 * Used when:
 * - User tries to transition from DELIVERED to PICKED_UP (invalid)
 * - User tries to change status of CANCELLED order (terminal state)
 * 
 * Results in: HTTP 409 Conflict
 */
public class InvalidStatusTransitionException extends RuntimeException {
    
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
    
    public InvalidStatusTransitionException(OrderStatus currentStatus, OrderStatus newStatus) {
        super(String.format(
            "Invalid status transition from %s to %s. Please check the allowed status flow.",
            currentStatus, newStatus
        ));
    }
}
