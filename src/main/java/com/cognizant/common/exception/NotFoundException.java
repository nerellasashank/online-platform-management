package com.cognizant.common.exception;

/**
 * NotFoundException — thrown when a requested entity does not exist
 *
 * Examples:
 *   productRepo.findById(999) → throws NotFoundException("Product not found: 999")
 *   orderRepo.findById(999)   → throws NotFoundException("Order not found: 999")
 *
 * V2 MIGRATION NOTE:
 *   In V2, Spring's @ExceptionHandler catches this and returns HTTP 404.
 */
public class NotFoundException extends AppException {

    public NotFoundException(String message) {
        super(message);
    }
}
