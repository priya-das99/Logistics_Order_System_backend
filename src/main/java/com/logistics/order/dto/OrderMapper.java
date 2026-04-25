package com.logistics.order.dto;

import com.logistics.order.model.Order;
import com.logistics.order.model.StatusHistory;

/**
 * Utility class for converting between Entities and DTOs.
 * 
 * This keeps conversion logic in one place and makes code cleaner.
 * Alternative: Use MapStruct library for automatic mapping (more advanced)
 */
public class OrderMapper {
    
    /**
     * Convert Order entity to OrderResponse DTO
     * 
     * Used when sending order data to client
     * 
     * @param order The order entity from database
     * @return OrderResponse DTO for API response
     */
    public static OrderResponse toOrderResponse(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setCustomerName(order.getCustomerName());
        response.setPickupAddress(order.getPickupAddress());
        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setCurrentStatus(order.getCurrentStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        
        return response;
    }
    
    /**
     * Convert StatusHistory entity to StatusHistoryResponse DTO
     * 
     * Used when sending status history to client
     * 
     * @param history The status history entity from database
     * @return StatusHistoryResponse DTO for API response
     */
    public static StatusHistoryResponse toStatusHistoryResponse(StatusHistory history) {
        if (history == null) {
            return null;
        }
        
        StatusHistoryResponse response = new StatusHistoryResponse();
        response.setId(history.getId());
        response.setStatus(history.getStatus());
        response.setTimestamp(history.getTimestamp());
        response.setRemarks(history.getRemarks());
        
        return response;
    }
    
    // ============================================
    // WHY THIS CLASS?
    // ============================================
    // 1. Centralized conversion logic
    // 2. Reusable across service layer
    // 3. Easy to maintain (change mapping in one place)
    // 4. Keeps service code clean
    //
    // Usage in service:
    // Order order = orderRepository.findById(id);
    // return OrderMapper.toOrderResponse(order);
}
