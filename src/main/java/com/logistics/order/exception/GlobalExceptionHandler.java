package com.logistics.order.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the application.
 * Catches exceptions thrown by controllers and converts them to proper HTTP responses.
 * 
 * @RestControllerAdvice - Applies to all @RestController classes
 * 
 * Why needed?
 * - Centralized error handling
 * - Consistent error response format
 * - Clean controller code (no try-catch blocks)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * Handle OrderNotFoundException.
     * 
     * Thrown when: Order with given ID doesn't exist
     * HTTP Status: 404 Not Found
     * 
     * Example response:
     * {
     *   "timestamp": "2026-04-26T10:30:00",
     *   "status": 404,
     *   "error": "Not Found",
     *   "message": "Order not found with id: 1"
     * }
     */
    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<Map<String, Object>> handleOrderNotFoundException(OrderNotFoundException ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", HttpStatus.NOT_FOUND.value());
        errorResponse.put("error", HttpStatus.NOT_FOUND.getReasonPhrase());
        errorResponse.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
    
    /**
     * Handle InvalidStatusTransitionException.
     * 
     * Thrown when: User tries invalid status transition (e.g., DELIVERED → CREATED)
     * HTTP Status: 409 Conflict
     * 
     * Example response:
     * {
     *   "timestamp": "2026-04-26T10:30:00",
     *   "status": 409,
     *   "error": "Conflict",
     *   "message": "Invalid status transition from DELIVERED to CREATED..."
     * }
     */
    @ExceptionHandler(InvalidStatusTransitionException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<Map<String, Object>> handleInvalidStatusTransitionException(
            InvalidStatusTransitionException ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", HttpStatus.CONFLICT.value());
        errorResponse.put("error", HttpStatus.CONFLICT.getReasonPhrase());
        errorResponse.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }
    
    /**
     * Handle validation errors.
     * 
     * Thrown when: @Valid annotation fails (e.g., @NotBlank, @Size violations)
     * HTTP Status: 400 Bad Request
     * 
     * Example request:
     * {
     *   "customerName": "J",  // Too short (min 2)
     *   "pickupAddress": "",  // Empty (NotBlank)
     *   "deliveryAddress": "456 Oak Ave"
     * }
     * 
     * Example response:
     * {
     *   "timestamp": "2026-04-26T10:30:00",
     *   "status": 400,
     *   "error": "Bad Request",
     *   "message": "Validation failed",
     *   "errors": {
     *     "customerName": "Customer name must be between 2 and 100 characters",
     *     "pickupAddress": "Pickup address is required"
     *   }
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException ex) {
        
        // Extract field errors
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        
        // Build error response
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
        errorResponse.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        errorResponse.put("message", "Validation failed");
        errorResponse.put("errors", fieldErrors);
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    
    /**
     * Handle all other unexpected exceptions.
     * 
     * Thrown when: Any unhandled exception occurs
     * HTTP Status: 500 Internal Server Error
     * 
     * Example response:
     * {
     *   "timestamp": "2026-04-26T10:30:00",
     *   "status": 500,
     *   "error": "Internal Server Error",
     *   "message": "An unexpected error occurred"
     * }
     * 
     * Note: In production, don't expose detailed error messages for security
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        errorResponse.put("error", HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        errorResponse.put("message", "An unexpected error occurred");
        // In development, you might want to include: ex.getMessage()
        // In production, keep it generic for security
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
