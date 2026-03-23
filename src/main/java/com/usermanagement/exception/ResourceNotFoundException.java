package com.usermanagement.exception;

/**
 * Thrown when requested resource doesn't exist
 * Example: User not found with id: 123
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}