package com.ecommerce.addressservice.exception;

/**
 * Thrown when a user tries to access another user's address.
 */
public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
