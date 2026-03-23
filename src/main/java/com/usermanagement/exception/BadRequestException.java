package com.usermanagement.exception;

/**
 * Thrown when request data is invalid
 * Example: Email already exists
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}