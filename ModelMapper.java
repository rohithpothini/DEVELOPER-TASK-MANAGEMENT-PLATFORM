package com.devtask.exception;

/**
 * Thrown when a requested entity (user, project, task) does not exist.
 * Maps cleanly to an HTTP 404 in the controller layer.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
