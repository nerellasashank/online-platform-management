package com.cognizant.common.exception;

/**
 * AppException — Base unchecked exception for the application
 *
 * All custom exceptions extend this.
 * Using RuntimeException means services don't need checked throws declarations,
 * keeping method signatures clean for V2 (Spring doesn't use checked exceptions).
 */
public class AppException extends RuntimeException {

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
