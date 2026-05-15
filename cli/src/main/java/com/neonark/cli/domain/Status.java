/* Status.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Lifecycle status for a Creature. Mirrors the status column on the backends creatures table. Two values: ACTIVE
for operational records, REMOVED for soft-deleted records that are kept for audit history but hidden from the default
list view. Enum keeps the value set closed so typos like "Removed" or "active!" cant reach the service layer. The names
match the DB exactly (uppercase ACTIVE/REMOVED) so there's no label-to-enum translation needed. */

package com.neonark.cli.domain;

public enum Status {

    ACTIVE,      // operational, appears in GET /api/creatures
    REMOVED;     // soft-deleted, hidden from list but retrievable by id

    /* Parses a status string from the backend into the enum, not case sensitive. Backend returns uppercase, but this is
    defensive in case a future change sends lowercase or mixed case. Returns null on no match. */
    public static Status fromInput(String input) {
        if (input == null) {
            return null;
        }
        String cleaned = input.trim().toUpperCase();
        for (Status status : values()) {
            if (status.name().equals(cleaned)) {
                return status;
            }
        }
        return null;
    }
}