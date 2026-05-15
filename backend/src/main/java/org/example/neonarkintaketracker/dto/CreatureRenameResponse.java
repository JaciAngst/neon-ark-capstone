/* CreatureRenameResponse.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Outgoing DTO for the rename route PUT /api/creatures/{id}/name. Returns oldName and newName as separate fields so
the response makes the change explicit, which matches the spec requirement that the rename response clearly show what
changed. Also includes id and habitatName for display context, so the CLI can confirm both which creature was renamed and
where it lives without a second request. Fulfills the rename response requirement for Capstone Route #4. */

package org.example.neonarkintaketracker.dto;

public record CreatureRenameResponse(
        Long id,                // creature id, unchanged by the rename
        String oldName,         // creatures.name value before the update
        String newName,         // creatures.name value after the update
        String habitatName      // display context, resolved from habitats.location
) {}