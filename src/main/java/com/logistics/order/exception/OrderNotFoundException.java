package com.logistics.order.exception;

/**
 * Exception thrown when an order is not found in the database.
 * 
 * Used when:
 * - User requests order by ID that doesn't exist
 * - User tries to update status of non-existent order
 * 
 * Results in: HTTP 404 Not Found
 */
public class OrderNotFoundException extends RuntimeException {
    
    public OrderNotFoundException(String message) {
        super(message);
    }
    
    public OrderNotFoundException(Long orderId) {
        super("Order not found with id: " + orderId);
    }
}
