/* Observation.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: JPA entity mapped to the observations table. One row per documented event about a creature, written by a user.
Many observations belong to one creature, and many observations are authored by one user (two many-to-one relationships).
Uses @ManyToOne with @JoinColumn so the entity holds Creature/User references directly rather than raw FK ids, which makes
the service layer cleaner when building response DTOs that need both the observer name and the creature name.
Fulfills the audit trail requirement for the GET /api/creatures/{id}/observations route in Capstone Instructions. */

package org.example.neonarkintaketracker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "observations")
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // server-assigned PK, matches observations.id

    /* Many observations to one creature. FetchType.LAZY because when reading the observations list we already know the
    creature, no need to re-load it on every row. optional=false enforces NOT NULL at the entity level to match the DB. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creature_id", nullable = false)
    private Creature creature; // matches observations.creature_id, links back to the observed creature

    /* Many observations to one author (user). EAGER because the response DTO always needs the authors name/email, so
    lazy-loading just creates an N+1 query problem when serializing a list of observations. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author; // matches observations.author_id, the user who recorded the observation

    @Column(nullable = false, columnDefinition = "TEXT")
    private String note; // free-text content of the observation, required, no length cap

    @Column(name = "observed_at", nullable = false)
    private LocalDateTime observedAt; // matches observations.observed_at, when the observation happened in reality

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt; // DB sets via DEFAULT NOW(), separate from observedAt for backdating support
}