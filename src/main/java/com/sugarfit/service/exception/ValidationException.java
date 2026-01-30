package com.sugarfit.service.exception;

/**
 * Exception thrown when input validation fails.
 * Used for invalid requests that don't meet business requirements.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
