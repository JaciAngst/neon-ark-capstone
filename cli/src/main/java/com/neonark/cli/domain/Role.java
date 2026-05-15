/* Role.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Access roles for a User. Mirrors the roles lookup table on the backend (seeded via V8). Two values: ADMIN can
access the governance routes like GET /api/admin/users, STAFF is the default access tier. Enum keeps the value set closed
so typos cant reach the service layer. Names match the DB exactly so no label translation is needed. */

package com.neonark.cli.domain;

public enum Role {

    ADMIN, // elevated access, can see admin routes
    STAFF; // standard access for day-to-day operations

    /* Parses a role string from the backend into the enum, not case sensitive. Returns null on no match. */
    public static Role fromInput(String input) {
        if (input == null) {
            return null; // null input is treated as no match, caller decides what to do
        }
        String cleaned = input.trim().toUpperCase(); // strip whitespace and normalize case
        for (Role role : values()) {
            if (role.name().equals(cleaned)) {
                return role; // match found
            }
        }
        return null; // input didnt match any known role
    }
}