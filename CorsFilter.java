package com.devtask.exception;

/**
 * Thrown when input data fails business validation rules
 * (empty fields, duplicate username, invalid status transition, etc).
 * Caught at the controller layer and converted into a clean error response,
 * instead of leaking stack traces to the user.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
