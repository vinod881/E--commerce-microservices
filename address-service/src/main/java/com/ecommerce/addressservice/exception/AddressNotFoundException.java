package com.ecommerce.addressservice.exception;

/**
 * Thrown when an address is not found or does not belong to the requesting user.
 */
public class AddressNotFoundException extends RuntimeException {

    public AddressNotFoundException(String message) {
        super(message);
    }

    public AddressNotFoundException(Long id) {
        super("Address not found with id: " + id);
    }
}
