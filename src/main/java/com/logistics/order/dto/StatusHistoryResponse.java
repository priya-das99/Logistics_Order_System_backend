package com.logistics.order.dto;

import com.logistics.order.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for sending status history data to the client.
 * Represents a single status change event.
 * 
 * Used in: GET /api/orders/{id}/history
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusHistoryResponse {
    
    /**
     * Unique identifier of this history entry
     */
    private Long id;
    
    /**
     * The status that was set at this point
     * Values: CREATED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
     */
    private OrderStatus status;
    
    /**
     * When this status change occurred
     * Format: ISO-8601 (e.g., "2026-04-26T10:30:00")
     */
    private LocalDateTime timestamp;
    
    /**
     * Optional remarks about this status change
     * Can be null if no remarks were provided
     */
    private String remarks;
    
    // ============================================
    // NOTICE: What's NOT included
    // ============================================
    // - order: Don't include full order object (circular reference)
    // - orderId: User already knows which order (from URL)
    //
    // Keeps response clean and avoids circular JSON serialization.
}
