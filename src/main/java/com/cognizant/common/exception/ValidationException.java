package com.cognizant.common.exception;

/**
 * ValidationException — thrown when business rule validation fails
 *
 * Examples:
 *   - Rating not between 1-5
 *   - Reviewing a product on an order not yet DELIVERED
 *   - Adding negative quantity to cart
 *   - Placing an order with an empty cart
 *
 * V2 MIGRATION NOTE:
 *   In V2, Spring's @ExceptionHandler catches this and returns HTTP 400.
 */
public class ValidationException extends AppException {

    public ValidationException(String message) {
        super(message);
    }
}
