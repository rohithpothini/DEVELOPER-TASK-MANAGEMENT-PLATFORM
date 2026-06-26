package com.devtask.exception;

/**
 * Thrown when a user attempts an action they are not permitted to perform,
 * e.g. updating a task they are not assigned to. Maps to HTTP 403.
 */
public class UnauthorizedActionException extends RuntimeException {

    public UnauthorizedActionException(String message) {
        super(message);
    }
}
