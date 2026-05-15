/* DuplicateWardenException.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Thrown when someone tries to add a Warden with an email that's already in use. Separate from IllegalArgumentException so
the menu can show a "duplicate" message instead of a generic "invalid input" one. RuntimeException so callers aren't
forced to declare it on every signature. */

package com.neonark.cli.service;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}