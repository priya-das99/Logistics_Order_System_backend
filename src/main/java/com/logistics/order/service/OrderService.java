package com.logistics.order.service;

import com.logistics.order.dto.CreateOrderRequest;
import com.logistics.order.dto.OrderResponse;
import com.logistics.order.dto.StatusHistoryResponse;
import com.logistics.order.dto.UpdateStatusRequest;

import java.util.List;

/**
 * Service interface for order operations.
 * Defines the contract for business logic.
 * 
 * Why interface?
 * - Allows multiple implementations (e.g., different business rules)
 * - Easy to mock for testing
 * - Clean separation of contract and implementation
 */
public interface OrderService {
    
    /**
     * Create a new order.
     * 
     * Business logic:
     * 1. Validate input (done by @Valid annotation)
     * 2. Create Order entity with CREATED status
     * 3. Save to database (generates ID)
     * 4. Generate order number using ID
     * 5. Create initial status history entry
     * 6. Return OrderResponse DTO
     * 
     * @param request The order creation request
     * @return Created order details
     */
    OrderResponse createOrder(CreateOrderRequest request);
    
    /**
     * Get a single order by ID.
     * 
     * @param id The order ID
     * @return Order details
     * @throws OrderNotFoundException if order doesn't exist
     */
    OrderResponse getOrderById(Long id);
    
    /**
     * Get all orders.
     * 
     * @return List of all orders
     */
    List<OrderResponse> getAllOrders();
    
    /**
     * Update order status.
     * 
     * Business logic:
     * 1. Find order (throw 404 if not found)
     * 2. Validate status transition (throw 409 if invalid)
     * 3. Update order status
     * 4. Create status history entry
     * 5. Return updated order
     * 
     * @param id The order ID
     * @param request The status update request
     * @return Updated order details
     * @throws OrderNotFoundException if order doesn't exist
     * @throws InvalidStatusTransitionException if transition is invalid
     */
    OrderResponse updateOrderStatus(Long id, UpdateStatusRequest request);
    
    /**
     * Get status history for an order.
     * 
     * @param id The order ID
     * @return List of status history entries (newest first)
     * @throws OrderNotFoundException if order doesn't exist
     */
    List<StatusHistoryResponse> getOrderHistory(Long id);
}
