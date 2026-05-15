package org.example.neonarkintaketracker.repository;

import org.example.neonarkintaketracker.entity.Creature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository for Creature entity — handles all database access for creatures.
 *
 * By extending JpaRepository<Creature, Long>, we get these methods for free:
 *   save(entity)      → insert or update
 *   findById(id)      → get one by primary key (returns Optional)
 *   findAll()         → get all creatures
 *   deleteById(id)    → delete by primary key
 *   count()           → count all rows
 *   findAll(Pageable) → get creatures with pagination
 *   findAll(Sort)     → get creatures sorted by field(s)
 *
 * No extra methods needed for basic CRUD functionality.
 */
@Repository
public interface CreatureRepository extends JpaRepository<Creature, Long> {
    // Spring Data JPA provides all basic CRUD + paging/sorting automatically

    /* Returns only creatures whose status is not REMOVED. Used by the GET /api/creatures route which the spec says must
    hide soft-deleted records from the default operational list. Derived from method name: SELECT * FROM creatures WHERE
    status <> ?. */
    List<Creature> findByStatusNot(String status);

    /* Checks whether a creature with the given name already exists in the given habitat, excluding the creature being
    renamed. Used by the rename validation to enforce the spec's UNIQUE (habitat_id, name) rule and return 409 Conflict
    instead of letting the DB constraint fire. Derived: SELECT EXISTS(... WHERE habitat.id = ? AND name = ? AND id <> ?). */
    boolean existsByHabitatIdAndNameAndIdNot(Long habitatId, String name, Long id);

}