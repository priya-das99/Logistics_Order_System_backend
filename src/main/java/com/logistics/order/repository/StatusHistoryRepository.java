package com.logistics.order.repository;

import com.logistics.order.model.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for StatusHistory entity.
 * Provides database operations for status history.
 * 
 * Spring Data JPA automatically implements this interface at runtime.
 */
@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    
    /**
     * Find all status history entries for a specific order.
     * Ordered by timestamp in descending order (newest first).
     * 
     * Spring Data JPA generates implementation from method name.
     * Method name pattern: findBy + FieldName + OrderBy + FieldName + Direction
     * 
     * Generated SQL:
     * SELECT * FROM status_history 
     * WHERE order_id = ? 
     * ORDER BY timestamp DESC
     * 
     * @param orderId The ID of the order
     * @return List of status history entries, newest first
     */
    List<StatusHistory> findByOrderIdOrderByTimestampDesc(Long orderId);
    
    // ============================================
    // FREE METHODS from JpaRepository<StatusHistory, Long>
    // ============================================
    // save(StatusHistory history) - Insert or update history
    // findById(Long id) - Find history by ID
    // findAll() - Get all history entries
    // deleteById(Long id) - Delete history by ID
    // ... and more!
}
