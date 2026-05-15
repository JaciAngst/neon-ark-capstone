package org.example.neonarkintaketracker.repository;

import org.example.neonarkintaketracker.entity.Habitat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Habitat entity — handles all database access for habitats.
 *
 * We need this repository so the service layer can verify that a habitat
 * exists before assigning a creature to it (used during creature creation).
 *
 * Extends JpaRepository<Habitat, Long> for standard CRUD operations.
 */
@Repository
public interface HabitatRepository extends JpaRepository<Habitat, Long> {
    // Standard CRUD methods provided by JpaRepository
}