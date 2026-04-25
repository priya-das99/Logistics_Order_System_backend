package com.logistics.order.service;

import com.logistics.order.dto.*;
import com.logistics.order.exception.InvalidStatusTransitionException;
import com.logistics.order.exception.OrderNotFoundException;
import com.logistics.order.model.Order;
import com.logistics.order.model.OrderStatus;
import com.logistics.order.model.StatusHistory;
import com.logistics.order.repository.OrderRepository;
import com.logistics.order.repository.StatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of OrderService.
 * Contains all business logic for order operations.
 * 
 * @Service - Marks this as a Spring service component
 * @RequiredArgsConstructor - Lombok generates constructor for final fields (dependency injection)
 * @Transactional - Ensures database operations are atomic (all or nothing)
 */
@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {
    
    // Dependencies injected by Spring via constructor
    private final OrderRepository orderRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    
    /**
     * Create a new order.
     * 
     * Flow:
     * 1. Create Order entity from request DTO
     * 2. Set initial status as CREATED
     * 3. Save to database (ID is auto-generated)
     * 4. Generate order number using the ID
     * 5. Save again with order number
     * 6. Create initial status history entry
     * 7. Convert entity to response DTO
     * 8. Return to controller
     */
    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        // Step 1: Create Order entity
        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        order.setPickupAddress(request.getPickupAddress());
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setCurrentStatus(OrderStatus.CREATED);
        
        // Step 2: Save to get auto-generated ID
        order = orderRepository.save(order);
        
        // Step 3: Generate order number using ID
        order.setOrderNumber("ORD-" + order.getId());
        
        // Step 4: Save again with order number
        order = orderRepository.save(order);
        
        // Step 5: Create initial status history entry
        createStatusHistory(order, OrderStatus.CREATED, "Order created");
        
        // Step 6: Convert to DTO and return
        return OrderMapper.toOrderResponse(order);
    }
    
    /**
     * Get order by ID.
     * 
     * Uses Optional.orElseThrow() pattern:
     * - If order exists: return it
     * - If not: throw OrderNotFoundException (handled by exception handler)
     */
    @Override
    @Transactional(readOnly = true)  // Optimization for read-only operation
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        
        return OrderMapper.toOrderResponse(order);
    }
    
    /**
     * Get all orders.
     * 
     * Uses Java Streams to convert List<Order> to List<OrderResponse>:
     * 1. Get all orders from repository
     * 2. Stream through each order
     * 3. Map each order to OrderResponse using mapper
     * 4. Collect results into a list
     */
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(OrderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Update order status.
     * 
     * This is the core business logic method!
     * 
     * Flow:
     * 1. Find order (throw 404 if not found)
     * 2. Validate status transition using enum method (throw 409 if invalid)
     * 3. Update order's current status
     * 4. Save order
     * 5. Create status history entry
     * 6. Return updated order
     */
    @Override
    public OrderResponse updateOrderStatus(Long id, UpdateStatusRequest request) {
        // Step 1: Find order or throw exception
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        
        // Step 2: Validate status transition
        OrderStatus currentStatus = order.getCurrentStatus();
        OrderStatus newStatus = request.getStatus();
        
        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new InvalidStatusTransitionException(currentStatus, newStatus);
        }
        
        // Step 3: Update status
        order.setCurrentStatus(newStatus);
        
        // Step 4: Save order (updatedAt timestamp auto-updated)
        order = orderRepository.save(order);
        
        // Step 5: Create status history entry
        createStatusHistory(order, newStatus, request.getRemarks());
        
        // Step 6: Return updated order
        return OrderMapper.toOrderResponse(order);
    }
    
    /**
     * Get status history for an order.
     * 
     * Flow:
     * 1. Verify order exists (throw 404 if not)
     * 2. Get history from repository (newest first)
     * 3. Convert each history entry to DTO
     * 4. Return list
     */
    @Override
    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> getOrderHistory(Long id) {
        // Step 1: Verify order exists
        if (!orderRepository.existsById(id)) {
            throw new OrderNotFoundException(id);
        }
        
        // Step 2: Get history (newest first)
        List<StatusHistory> historyList = statusHistoryRepository
                .findByOrderIdOrderByTimestampDesc(id);
        
        // Step 3: Convert to DTOs
        return historyList.stream()
                .map(OrderMapper::toStatusHistoryResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Helper method to create status history entry.
     * 
     * This is private - only used internally by this service.
     * Keeps code DRY (Don't Repeat Yourself).
     * 
     * @param order The order
     * @param status The status to record
     * @param remarks Optional remarks
     */
    private void createStatusHistory(Order order, OrderStatus status, String remarks) {
        StatusHistory history = new StatusHistory();
        history.setOrder(order);
        history.setStatus(status);
        history.setRemarks(remarks);
        
        statusHistoryRepository.save(history);
    }
}
