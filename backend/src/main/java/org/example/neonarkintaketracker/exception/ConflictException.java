/* ConflictException.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Custom runtime exception for business-rule conflicts that the API must surface as HTTP 409. Thrown by the service
layer when a request is well-formed but violates a domain rule, e.g. trying to rename a creature to a name already used in
the same habitat, or trying to remove a creature that still has active feeding schedules. Separate from NotFoundException
(404) and BadRequestException (400) so the GlobalExceptionHandler can map each to the correct status without inspecting
the message text. Fulfills the 409 Conflict requirement from Capstone Routes #3, #4, #5. */

package org.example.neonarkintaketracker.exception;

public class ConflictException extends RuntimeException {

    /* Constructor takes a human-readable message that the API echoes back to the client in the error body, so the CLI can
    surface a specific reason like "name already exists in this habitat" rather than a generic 409. */
    public ConflictException(String message) {
        super(message);
    }
}