package com.jobportal.exception;

/**
 * Thrown when a client request violates business rules or input invariants.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
