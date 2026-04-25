package com.logistics.order.dto;

import com.logistics.order.model.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating order status.
 * Contains only the fields needed for status update.
 * 
 * Used in: PUT /api/orders/{id}/status
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStatusRequest {
    
    /**
     * New status to set
     * 
     * Validation:
     * - @NotNull: Must provide a status
     * 
     * Business logic (validated in service):
     * - Must be a valid transition from current status
     * - Example: CREATED → PICKED_UP (valid)
     * - Example: DELIVERED → CREATED (invalid)
     */
    @NotNull(message = "Status is required")
    private OrderStatus status;
    
    /**
     * Optional remarks/notes about this status change
     * 
     * Examples:
     * - "Package collected from sender"
     * - "Delayed due to weather conditions"
     * - "Customer not available, will retry tomorrow"
     * 
     * Validation:
     * - Optional (can be null or empty)
     * - @Size: Maximum 1000 characters if provided
     */
    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    private String remarks;
    
    // ============================================
    // NOTICE: What's NOT included
    // ============================================
    // - orderId: Comes from URL path parameter
    // - timestamp: Auto-set by Hibernate
    // - Other order fields: Only status changes
    //
    // Focused DTO - only what's needed for this operation!
}
