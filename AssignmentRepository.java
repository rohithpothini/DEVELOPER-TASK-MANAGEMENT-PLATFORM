package com.devtask.util;

import com.devtask.exception.ValidationException;

/**
 * Centralized input validation helpers, reused across the service layer.
 * Keeping validation logic in one place (instead of repeating null/blank
 * checks everywhere) follows the DRY principle and makes the rules easy
 * to find and unit test.
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty");
        }
    }

    public static void requireNonNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " cannot be empty");
        }
    }

    public static void requireValidEmail(String email) {
        requireNonBlank(email, "Email");
        if (!email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidationException("Email format is invalid: " + email);
        }
    }

    public static void requireMinLength(String value, int minLength, String fieldName) {
        if (value == null || value.trim().length() < minLength) {
            throw new ValidationException(
                    fieldName + " must be at least " + minLength + " characters long");
        }
    }
}
