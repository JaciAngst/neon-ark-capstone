/* FeedingResponse.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Outgoing DTO for the GET /api/feedings?time=HH:MM route. One row per scheduled feeding at the requested time.
Flattens the creature reference into creatureId, creatureName, and habitatName so the CLI can render the operational
checklist directly without traversing the FeedingSchedule -> Creature -> Habitat object graph. feedTime echoes back the
queried time, which is useful when the CLI displays the heading. Fulfills the response row shape for Capstone Route #7. */

package org.example.neonarkintaketracker.dto;

import java.time.LocalTime;

public record FeedingResponse(
        Long feedingId,         // PK of the feeding_schedules row, useful for future edit/delete features
        Long creatureId,        // FK to creatures.id, the creature to feed
        String creatureName,    // resolved from creatures.name for display
        String habitatName,     // resolved from habitats.location, tells staff where to go
        LocalTime feedTime      // matches the queried time, included for response self-description
) {}