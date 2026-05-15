/* CreatureObservationsResponse.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Outgoing DTO for the GET /api/creatures/{id}/observations route. Bundles the creature snapshot with the full list
of observations for that creature so the CLI can render a single section without a second request. observations is sorted
newest-first at the repository layer so this DTO does not need to re-sort. The list may be empty if the creature has no
observations on record yet, which is a valid state, not an error. Fulfills the response shape requirement for Capstone Route #6. */

package org.example.neonarkintaketracker.dto;

import java.util.List;

public record CreatureObservationsResponse(
        Long id,                                    // creature PK
        String name,                                // creature name for display
        String species,                             // species label
        String status,                              // ACTIVE/REMOVED lifecycle marker
        String habitatName,                         // habitat display name
        List<ObservationResponse> observations      // observation history, may be empty, sorted newest-first
) {}