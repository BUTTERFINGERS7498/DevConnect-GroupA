package com.devconnect.DevConnect.exception;

/**
 * Thrown when a unique field (email / phone) already belongs to another developer.
 * Mapped to HTTP 409 by the global exception handler.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
