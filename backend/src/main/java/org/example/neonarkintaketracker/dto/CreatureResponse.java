/* CreatureResponse.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Outgoing DTO mapped from the Creature entity for routes that return creature data to the client. Defines the exact
JSON shape the API exposes for list and detail views. Adds status (lifecycle marker) and habitatName (resolved from the
Habitat relationship via join) so the response carries everything the CLI needs to render rows without a second request.
DB-managed fields like id and createdAt are read-only in this shape, since CreatureRequest is the only path to set or
modify them. Fulfills the response field requirements for GET /api/creatures and GET /api/creatures/{id} in Capstone
Instructions. */

package org.example.neonarkintaketracker.dto;

import java.time.LocalDateTime;

public record CreatureResponse(
        Long id,                  // server-assigned PK, matches creatures.id
        String name,              // creature display name
        String species,           // species label
        String dangerLevel,       // LOW/MEDIUM/HIGH from controlled vocab
        String condition,         // STABLE/QUARANTINED/CRITICAL, health state
        String status,            // ACTIVE/REMOVED, lifecycle state, soft-delete marker
        String notes,             // optional free-text observations
        Long habitatId,           // FK to habitats.id, kept for backward compatibility with existing clients
        String habitatName,       // resolved from creatures.habitat -> habitats.location, the descriptive label staff use day-to-day
        LocalDateTime createdAt   // DB-assigned timestamp, read-only from the clients perspective
) {}