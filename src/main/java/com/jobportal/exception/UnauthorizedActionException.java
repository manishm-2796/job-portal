package com.jobportal.exception;

/**
 * Thrown when an authenticated user attempts an action they do not own or permit.
 */
public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}
