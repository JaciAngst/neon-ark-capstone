/* Creature.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Client-side representation of a Creature row from the backend. Matches the CreatureResponse DTO shape from
GET /api/creatures and GET /api/creatures/{id}. Fields are deserialized from JSON by Jackson, so the field names must
match the JSON property names exactly. Plain old data class with public getters, no business logic, since the CLI service
layer is what does any transformation work. Lombok is not used here because this is a plain Maven project without the
Spring Boot starter-data-jpa bundle, just a manual class. */

package com.neonark.cli.model;

import java.time.LocalDateTime;

public class Creature {

    private Long id;                    // server-assigned PK
    private String name;                // display name
    private String species;             // species label
    private String dangerLevel;         // LOW/MEDIUM/HIGH
    private String condition;           // STABLE/QUARANTINED/CRITICAL, health state
    private String status;              // ACTIVE/REMOVED, lifecycle state
    private String notes;               // optional free text
    private Long habitatId;             // FK to habitats.id
    private String habitatName;         // resolved display name for the habitat
    private LocalDateTime createdAt;    // DB-assigned timestamp

    /* No-args constructor required by Jackson for deserialization. Jackson calls the no-arg constructor, then sets each
    field through the setter or directly. Without this, Jackson cant build the object from JSON. */
    public Creature() {
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSpecies() { return species; }
    public String getDangerLevel() { return dangerLevel; }
    public String getCondition() { return condition; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
    public Long getHabitatId() { return habitatId; }
    public String getHabitatName() { return habitatName; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters (Jackson uses these to populate fields from JSON)
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setSpecies(String species) { this.species = species; }
    public void setDangerLevel(String dangerLevel) { this.dangerLevel = dangerLevel; }
    public void setCondition(String condition) { this.condition = condition; }
    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setHabitatId(Long habitatId) { this.habitatId = habitatId; }
    public void setHabitatName(String habitatName) { this.habitatName = habitatName; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}