/* ObservationResponse.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Outgoing DTO representing a single observation record. Used as the row shape inside the observations array on the
GET /api/creatures/{id}/observations route. Flattens authorship into authorFullName and authorEmail so the CLI can display
who wrote the note without traversing nested user objects. observedAt is the real-world event timestamp, separate from
createdAt which the DB sets at insert time. Fulfills the observation row shape requirement for Capstone Route #6. */

package org.example.neonarkintaketracker.dto;

import java.time.LocalDateTime;

public record ObservationResponse(
        Long id,                    // observation PK, matches observations.id
        String note,                // free-text content from observations.note
        LocalDateTime observedAt,   // when the observation happened in reality
        Long authorId,              // FK to users.id, useful for follow-up lookups
        String authorFullName,      // resolved from observations.author -> users.full_name
        String authorEmail          // resolved from observations.author -> users.email
) {}