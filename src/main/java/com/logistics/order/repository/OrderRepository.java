package com.logistics.order.repository;

import com.logistics.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Order entity.
 * Provides database operations for orders.
 * 
 * Spring Data JPA automatically implements this interface at runtime.
 * No need to write implementation code!
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find order by order number.
     * 
     * Spring Data JPA automatically generates the implementation based on method name.
     * Method name pattern: findBy + FieldName
     * 
     * Generated SQL:
     * SELECT * FROM orders WHERE order_number = ?
     * 
     * @param orderNumber The order number to search for
     * @return Optional containing the order if found, empty otherwise
     */
    Optional<Order> findByOrderNumber(String orderNumber);
    
    // ============================================
    // FREE METHODS from JpaRepository<Order, Long>
    // ============================================
    // You get these methods automatically without writing code:
    //
    // save(Order order) - Insert or update order
    // findById(Long id) - Find order by ID
    // findAll() - Get all orders
    // deleteById(Long id) - Delete order by ID
    // count() - Count total orders
    // existsById(Long id) - Check if order exists
    // ... and 15+ more methods!
}
