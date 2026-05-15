/* CreatureAPI.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Interface that defines the methods for talking to the Creature backend routes. Service layer depends on this
interface, not on the concrete HTTP implementation, so a mock or stubbed implementation could be plugged in for testing
without rewriting the service layer. Each method maps directly to one capstone route. Methods throw RuntimeException for
network or server errors, ConflictException for 409, and IllegalArgumentException for 404, so the menu layer can present
appropriate messages. */

package com.neonark.cli.api;

import com.neonark.cli.model.Creature;

import java.util.List;

public interface CreatureAPI {

    /* Maps to GET /api/creatures. Returns active creatures only (REMOVED are hidden by the backend service layer). */
    List<Creature> getAllCreatures();

    /* Maps to GET /api/creatures/{id}. Returns the creature even if status is REMOVED (single-id lookup does not filter). */
    Creature getCreatureById(Long id);

    /* Maps to POST /api/creatures. Sends a new creature for the backend to create, returns the saved creature with
    server-assigned id and createdAt. The Creature passed in should have id and createdAt left as null. */
    Creature createCreature(Creature toCreate);

    /* Maps to PUT /api/creatures/{id}/name. Returns a CreatureRename result with old and new name. Using Object as the
    return type here because the rename response shape doesnt match Creature exactly. The HTTP implementation parses it
    into a Map<String,Object> and the service extracts what it needs. */
    Object renameCreature(Long id, String newName);

    /* Maps to DELETE /api/creatures/{id}. Returns the updated creature with status=REMOVED. */
    Creature softDeleteCreature(Long id);

    /* Maps to GET /api/creatures/{id}/observations. Returns the parsed JSON as a generic Object since the response
    shape mixes creature fields and a nested observations array. Service layer pulls what it needs for display. */
    Object getCreatureWithObservations(Long id);
}