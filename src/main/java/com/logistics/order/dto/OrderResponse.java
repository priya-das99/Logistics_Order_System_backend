package com.logistics.order.dto;

import com.logistics.order.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for sending order data to the client.
 * Contains all information a user needs to see about an order.
 * 
 * Used in responses for:
 * - POST /api/orders (create order)
 * - GET /api/orders/{id} (get single order)
 * - GET /api/orders (list all orders)
 * - PUT /api/orders/{id}/status (update status)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    
    /**
     * Unique identifier (database primary key)
     */
    private Long id;
    
    /**
     * Human-readable order number
     * Example: "ORD-1", "ORD-2", "ORD-123"
     */
    private String orderNumber;
    
    /**
     * Customer name
     */
    private String customerName;
    
    /**
     * Pickup address
     */
    private String pickupAddress;
    
    /**
     * Delivery address
     */
    private String deliveryAddress;
    
    /**
     * Current status of the order
     * Values: CREATED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
     */
    private OrderStatus currentStatus;
    
    /**
     * When the order was created
     * Format: ISO-8601 (e.g., "2026-04-26T10:30:00")
     */
    private LocalDateTime createdAt;
    
    /**
     * When the order was last updated
     * Format: ISO-8601 (e.g., "2026-04-26T15:45:00")
     */
    private LocalDateTime updatedAt;
    
    // ============================================
    // NOTICE: What's NOT included
    // ============================================
    // - statusHistory: Not included here to keep response light
    //   Available via separate endpoint: GET /api/orders/{id}/history
    //
    // This keeps the response focused and efficient.
    // If user needs history, they make a separate request.
}
