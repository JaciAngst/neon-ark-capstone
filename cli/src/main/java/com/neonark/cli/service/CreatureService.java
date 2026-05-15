/* CreatureService.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Service layer for creature operations. Sits between the menu (UI) and the CreatureAPI (HTTP). Holds onto the
API reference and exposes domain-level methods that the menu calls. Mostly thin pass-throughs since the backend does the
real work, but the service is where any client-side transformation or convenience methods would live. */

package com.neonark.cli.service;

import com.neonark.cli.api.CreatureAPI;
import com.neonark.cli.model.Creature;

import java.util.List;

public class CreatureService {

    private final CreatureAPI api; // injected at construction, never new'd inside this class

    public CreatureService(CreatureAPI api) {
        this.api = api; // hold onto the API ref for the life of this service
    }

    /* Returns all active creatures. Backend already filters out REMOVED, so this is just a passthrough. */
    public List<Creature> listAllCreatures() {
        return api.getAllCreatures(); // delegate straight to the HTTP layer
    }

    /* Returns a single creature by id. Backend returns 200 with the creature, or 404 which the API layer surfaces as
    IllegalArgumentException. */
    public Creature getCreature(Long id) {
        return api.getCreatureById(id); // 404 path becomes IllegalArgumentException upstream
    }

    /* Creates a new creature. Builds a Creature object from the menus collected inputs, sends it through the API,
    returns the saved version with server-assigned id and createdAt. */
    public Creature registerCreature(String name, String species, String dangerLevel,
                                     String condition, String notes, Long habitatId) {
        Creature toCreate = new Creature(); // empty creature, fields filled below
        toCreate.setName(name); // user-provided display name
        toCreate.setSpecies(species); // user-provided species label
        toCreate.setDangerLevel(dangerLevel); // LOW/MEDIUM/HIGH from the menu prompt
        toCreate.setCondition(condition); // STABLE/QUARANTINED/CRITICAL
        toCreate.setNotes(notes); // optional notes, may be empty string
        toCreate.setHabitatId(habitatId); // FK to an existing habitat
        // status and createdAt left null on purpose, server fills them in
        return api.createCreature(toCreate); // returns the saved creature with id assigned
    }

    /* Renames a creature. Returns the raw response Object since the menu just needs to read oldName/newName/habitatName
    for the confirmation display, no point in defining a CreatureRename model class for one screen. */
    public Object renameCreature(Long id, String newName) {
        return api.renameCreature(id, newName); // throws ConflictException on 409 from API layer
    }

    /* Soft-deletes a creature. Returns the updated creature so the menu can confirm the new status to the user. */
    public Creature removeCreature(Long id) {
        return api.softDeleteCreature(id); // returns creature with status=REMOVED
    }

    /* Gets a creature plus its observations. Returns the raw response Object, same rationale as renameCreature,
    menu reads what it needs out of the nested structure. */
    public Object getCreatureWithObservations(Long id) {
        return api.getCreatureWithObservations(id); // 404 path becomes IllegalArgumentException upstream
    }
}