/* ObservationRepository.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Spring Data JPA repository for the Observation entity. Extends JpaRepository<Observation, Long> to inherit save/
findById/findAll/deleteById and the rest of the standard CRUD surface, plus paging and sorting variants. Adds a derived
query method findByCreatureIdOrderByObservedAtDesc to serve the per-creature observation history in newest-first order,
which is what the GET /api/creatures/{id}/observations route needs. */

package org.example.neonarkintaketracker.repository;

import org.example.neonarkintaketracker.entity.Observation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObservationRepository extends JpaRepository<Observation, Long> {

    /* Derived query method. Spring Data parses the method name and builds the SQL automatically:
    SELECT * FROM observations WHERE creature_id = ? ORDER BY observed_at DESC. No need to write @Query, Spring handles the
    plumbing. Backs the per-creature observation history view in the capstone observations route. */
    List<Observation> findByCreatureIdOrderByObservedAtDesc(Long creatureId);
}