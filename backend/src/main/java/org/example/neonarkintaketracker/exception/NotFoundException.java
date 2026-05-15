package org.example.neonarkintaketracker.exception;

/**
 * Custom exception thrown when a requested resource does not exist.
 *
 * Used when:
 *   - GET /api/creatures/{id} requests a creature that doesn't exist
 *   - POST /api/creatures references a habitat_id that doesn't exist
 *
 * This exception is caught by GlobalExceptionHandler and converted
 * into a clean 404 response with no stack trace or internal details.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}