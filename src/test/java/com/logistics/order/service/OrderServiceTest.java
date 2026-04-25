package com.logistics.order.service;

import com.logistics.order.dto.CreateOrderRequest;
import com.logistics.order.dto.OrderResponse;
import com.logistics.order.dto.UpdateStatusRequest;
import com.logistics.order.exception.InvalidStatusTransitionException;
import com.logistics.order.exception.OrderNotFoundException;
import com.logistics.order.model.Order;
import com.logistics.order.model.OrderStatus;
import com.logistics.order.model.StatusHistory;
import com.logistics.order.repository.OrderRepository;
import com.logistics.order.repository.StatusHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderService.
 * Tests business logic in isolation using mocks.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private StatusHistoryRepository statusHistoryRepository;
    
    @InjectMocks
    private OrderServiceImpl orderService;
    
    private Order testOrder;
    private CreateOrderRequest createRequest;
    
    @BeforeEach
    void setUp() {
        // Setup test data
        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setOrderNumber("ORD-1");
        testOrder.setCustomerName("John Doe");
        testOrder.setPickupAddress("123 Main St");
        testOrder.setDeliveryAddress("456 Oak Ave");
        testOrder.setCurrentStatus(OrderStatus.CREATED);
        
        createRequest = new CreateOrderRequest();
        createRequest.setCustomerName("John Doe");
        createRequest.setPickupAddress("123 Main St");
        createRequest.setDeliveryAddress("456 Oak Ave");
    }
    
    @Test
    @DisplayName("Should create order successfully")
    void testCreateOrder_Success() {
        // Arrange
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        OrderResponse response = orderService.createOrder(createRequest);
        
        // Assert
        assertNotNull(response);
        assertEquals("ORD-1", response.getOrderNumber());
        assertEquals("John Doe", response.getCustomerName());
        assertEquals(OrderStatus.CREATED, response.getCurrentStatus());
        
        // Verify interactions
        verify(orderRepository, times(2)).save(any(Order.class)); // Save twice (for ID and order number)
        verify(statusHistoryRepository, times(1)).save(any(StatusHistory.class));
    }
    
    @Test
    @DisplayName("Should get order by ID successfully")
    void testGetOrderById_Success() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        
        // Act
        OrderResponse response = orderService.getOrderById(1L);
        
        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("ORD-1", response.getOrderNumber());
        
        verify(orderRepository, times(1)).findById(1L);
    }
    
    @Test
    @DisplayName("Should throw OrderNotFoundException when order not found")
    void testGetOrderById_NotFound() {
        // Arrange
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderById(999L);
        });
        
        verify(orderRepository, times(1)).findById(999L);
    }
    
    @Test
    @DisplayName("Should get all orders successfully")
    void testGetAllOrders_Success() {
        // Arrange
        Order order2 = new Order();
        order2.setId(2L);
        order2.setOrderNumber("ORD-2");
        order2.setCustomerName("Jane Smith");
        order2.setCurrentStatus(OrderStatus.DELIVERED);
        
        when(orderRepository.findAll()).thenReturn(Arrays.asList(testOrder, order2));
        
        // Act
        List<OrderResponse> responses = orderService.getAllOrders();
        
        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("ORD-1", responses.get(0).getOrderNumber());
        assertEquals("ORD-2", responses.get(1).getOrderNumber());
        
        verify(orderRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Should update status successfully with valid transition")
    void testUpdateOrderStatus_ValidTransition() {
        // Arrange
        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(OrderStatus.PICKED_UP);
        request.setRemarks("Package collected");
        
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        OrderResponse response = orderService.updateOrderStatus(1L, request);
        
        // Assert
        assertNotNull(response);
        assertEquals(OrderStatus.PICKED_UP, testOrder.getCurrentStatus());
        
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(statusHistoryRepository, times(1)).save(any(StatusHistory.class));
    }
    
    @Test
    @DisplayName("Should throw exception for invalid status transition")
    void testUpdateOrderStatus_InvalidTransition() {
        // Arrange
        testOrder.setCurrentStatus(OrderStatus.DELIVERED); // Terminal state
        
        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(OrderStatus.PICKED_UP); // Cannot go back
        
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        
        // Act & Assert
        assertThrows(InvalidStatusTransitionException.class, () -> {
            orderService.updateOrderStatus(1L, request);
        });
        
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class)); // Should not save
        verify(statusHistoryRepository, never()).save(any(StatusHistory.class)); // Should not create history
    }
    
    @Test
    @DisplayName("Should throw exception when updating non-existent order")
    void testUpdateOrderStatus_OrderNotFound() {
        // Arrange
        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(OrderStatus.PICKED_UP);
        
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.updateOrderStatus(999L, request);
        });
        
        verify(orderRepository, times(1)).findById(999L);
    }
    
    @Test
    @DisplayName("Should get order history successfully")
    void testGetOrderHistory_Success() {
        // Arrange
        StatusHistory history1 = new StatusHistory();
        history1.setId(1L);
        history1.setStatus(OrderStatus.CREATED);
        
        StatusHistory history2 = new StatusHistory();
        history2.setId(2L);
        history2.setStatus(OrderStatus.PICKED_UP);
        
        when(orderRepository.existsById(1L)).thenReturn(true);
        when(statusHistoryRepository.findByOrderIdOrderByTimestampDesc(1L))
                .thenReturn(Arrays.asList(history2, history1));
        
        // Act
        var responses = orderService.getOrderHistory(1L);
        
        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(OrderStatus.PICKED_UP, responses.get(0).getStatus()); // Newest first
        assertEquals(OrderStatus.CREATED, responses.get(1).getStatus());
        
        verify(orderRepository, times(1)).existsById(1L);
        verify(statusHistoryRepository, times(1)).findByOrderIdOrderByTimestampDesc(1L);
    }
    
    @Test
    @DisplayName("Should throw exception when getting history for non-existent order")
    void testGetOrderHistory_OrderNotFound() {
        // Arrange
        when(orderRepository.existsById(999L)).thenReturn(false);
        
        // Act & Assert
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderHistory(999L);
        });
        
        verify(orderRepository, times(1)).existsById(999L);
        verify(statusHistoryRepository, never()).findByOrderIdOrderByTimestampDesc(any());
    }
}
