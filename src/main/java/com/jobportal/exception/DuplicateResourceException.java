package com.jobportal.exception;

/**
 * Thrown when attempting to create or update a resource that violates uniqueness.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
