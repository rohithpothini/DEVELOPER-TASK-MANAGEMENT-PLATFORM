package com.devtask.exception;

/**
 * Wraps low-level java.sql.SQLException so the rest of the application
 * (service/controller layers) does not need to deal with checked SQL
 * exceptions directly. This keeps the repository layer the single place
 * that "knows" about JDBC.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
