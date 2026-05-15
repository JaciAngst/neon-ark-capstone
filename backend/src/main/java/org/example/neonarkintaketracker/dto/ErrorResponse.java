package org.example.neonarkintaketracker.dto;

import java.time.LocalDateTime;

/**
 * Standard error response DTO — returned for ALL error cases.
 *
 * Provides a consistent, predictable error format for the client.
 * Never includes stack traces, internal class names, or system details.
 *
 * Fields:
 *   status    → HTTP status code (e.g., 400, 404)
 *   message   → human-readable error description
 *   timestamp → when the error occurred
 */
public record ErrorResponse(
        int status,
        String message,
        LocalDateTime timestamp
) {}