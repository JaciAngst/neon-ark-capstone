/* BadRequestException.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Custom runtime exception for malformed or semantically invalid input that Bean Validation cant catch on its own.
@Valid handles annotation-driven rules on request bodies, but query params and path variables (like the feeding time
parameter) go through manual parsing in the service layer. When parsing fails, throwing this exception lets the
GlobalExceptionHandler return a clean 400 with a specific message rather than letting a NumberFormatException or
DateTimeParseException bubble up as a generic 500. Fulfills the 400 Bad Request requirement from Capstone Route #7. */

package org.example.neonarkintaketracker.exception;

public class BadRequestException extends RuntimeException {

    /* Carries a message describing exactly which input failed and why, e.g. "Invalid time format, expected HH:MM". */
    public BadRequestException(String message) {
        super(message);
    }
}