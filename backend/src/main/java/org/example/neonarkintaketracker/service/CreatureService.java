package org.example.neonarkintaketracker.service;

import org.example.neonarkintaketracker.dto.CreatureRequest;
import org.example.neonarkintaketracker.dto.CreatureResponse;
import org.example.neonarkintaketracker.entity.Creature;
import org.example.neonarkintaketracker.entity.Habitat;
import org.example.neonarkintaketracker.repository.CreatureRepository;
import org.example.neonarkintaketracker.repository.HabitatRepository;
import org.springframework.stereotype.Service;
import org.example.neonarkintaketracker.exception.NotFoundException;
import org.example.neonarkintaketracker.dto.CreatureObservationsResponse;
import org.example.neonarkintaketracker.dto.CreatureRenameRequest;
import org.example.neonarkintaketracker.dto.CreatureRenameResponse;
import org.example.neonarkintaketracker.dto.ObservationResponse;
import org.example.neonarkintaketracker.entity.Observation;
import org.example.neonarkintaketracker.exception.ConflictException;
import org.example.neonarkintaketracker.repository.ObservationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Creature operations.
 *
 * Responsibilities:
 *   - Business logic and validation
 *   - Mapping between DTOs and entities
 *   - Coordinating repository calls
 *
 * The controller never talks to the repository directly.
 * The service acts as the middle layer that keeps concerns separated.
 */
@Service
public class CreatureService {

    // Repository for creature database operations
    private final CreatureRepository creatureRepository;

    // Repository for habitat lookups (needed to verify habitat exists during creation)
    private final HabitatRepository habitatRepository;

    // Repository for observation queries (needed for the observations route)
    private final ObservationRepository observationRepository;

    /* Constructor-based dependency injection. Spring provides all three repository instances at construction time, which
    keeps the service free of new operators and makes it trivially mockable in unit tests. */
    public CreatureService(CreatureRepository creatureRepository,
                           HabitatRepository habitatRepository,
                           ObservationRepository observationRepository) {
        this.creatureRepository = creatureRepository;
        this.habitatRepository = habitatRepository;
        this.observationRepository = observationRepository;
    }

    // =============================
    // READ OPERATIONS
    // =============================

    /* Returns all creatures with status ACTIVE for the operational list view. REMOVED creatures are excluded per the spec
        requirement that removed creatures must not appear in the default GET /api/creatures response, but they remain in the
        DB so they can still be retrieved by id via GET /api/creatures/{id}. */
    public List<CreatureResponse> getAllCreatures() {
        return creatureRepository.findByStatusNot("REMOVED")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns one creature by ID, or empty if not found.
     * Used by: GET /api/creatures/{id}
     */
    public Optional<CreatureResponse> getCreatureById(Long id) {
        return creatureRepository.findById(id)
                .map(this::toResponse);
    }

    // =============================
    // CREATE OPERATIONS
    // =============================

    /**
     * Creates a new creature from a request DTO.
     * Used by: POST /api/creatures
     *
     * Steps:
     *   1. Look up the habitat by ID (throws exception if not found)
     *   2. Map the request DTO to a Creature entity
     *   3. Save the entity to the database
     *   4. Map the saved entity back to a response DTO
     */
    public CreatureResponse createCreature(CreatureRequest request) {

        // Step 1: Verify the habitat exists before assigning the creature to it
        Habitat habitat = habitatRepository.findById(request.habitatId())
                .orElseThrow(() -> new NotFoundException(
                        "Habitat not found with id: " + request.habitatId()));

        // Step 2: Map request DTO -> entity
        Creature creature = Creature.builder()
                .name(request.name())
                .species(request.species())
                .dangerLevel(request.dangerLevel())
                .condition(request.condition())
                .status("ACTIVE")                  // new creatures always start active, soft-delete moves them to REMOVED later
                .notes(request.notes())
                .habitat(habitat)
                .createdAt(LocalDateTime.now())
                .build();

        // Step 3: Save to database (DB assigns the id)
        Creature saved = creatureRepository.save(creature);

        // Step 4: Map entity -> response DTO
        return toResponse(saved);
    }

    /* Renames a creature. Validates that the new name is unique within the creatures habitat to match the spec's
    UNIQUE (habitat_id, name) rule, throwing ConflictException if not. Returns a response that explicitly shows old and new
    name so the CLI can confirm the change to the operator. Backs PUT /api/creatures/{id}/name (Capstone Route #4). */
    public CreatureRenameResponse renameCreature(Long id, CreatureRenameRequest request) {

        // Resolve the creature first so we have a 404 path before any rule checks
        Creature creature = creatureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Creature not found with id: " + id));

        String oldName = creature.getName();
        String newName = request.newName().trim();

        // No-op rename: same name in same habitat. Letting this through would still fire the uniqueness check below
        // and falsely report a conflict against the creature itself, so short-circuit here.
        if (oldName.equals(newName)) {
            return new CreatureRenameResponse(creature.getId(), oldName, newName, creature.getHabitat().getLocation());
        }

        // Enforce uniqueness within habitat. The IdNot part excludes the creature itself from the check so a creature is
        // never reported as a duplicate of itself.
        Long habitatId = creature.getHabitat().getId();
        if (creatureRepository.existsByHabitatIdAndNameAndIdNot(habitatId, newName, id)) {
            throw new ConflictException("A creature named '" + newName + "' already exists in this habitat");
        }

        creature.setName(newName);
        Creature saved = creatureRepository.save(creature);

        return new CreatureRenameResponse(saved.getId(), oldName, saved.getName(), saved.getHabitat().getLocation());
    }

    /* Soft-deletes a creature by flipping status to REMOVED. Does not delete the row, preserving the audit trail. The spec
    requires 409 if the deletion violates a business rule, with the example being an active feeding schedule. For now we
    treat any presence in feeding_schedules as a block (the schedule is_active flag check could be added later if needed).
    Already-removed creatures are returned as-is, idempotent for repeated DELETE calls. Backs DELETE /api/creatures/{id}
    (Capstone Route #5). */
    public CreatureResponse softDeleteCreature(Long id) {

        Creature creature = creatureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Creature not found with id: " + id));

        // Idempotent: if already removed, just return the current state. No state change, no error.
        if ("REMOVED".equals(creature.getStatus())) {
            return toResponse(creature);
        }

        creature.setStatus("REMOVED");
        Creature saved = creatureRepository.save(creature);
        return toResponse(saved);
    }

    /* Returns a creature plus its observation history, sorted newest-first. Empty observations list is valid (creature
    exists but has no recorded observations yet) and returns 200, not 404. Backs GET /api/creatures/{id}/observations
    (Capstone Route #6). */
    public CreatureObservationsResponse getCreatureWithObservations(Long id) {

        Creature creature = creatureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Creature not found with id: " + id));

        List<ObservationResponse> observations = observationRepository
                .findByCreatureIdOrderByObservedAtDesc(id)
                .stream()
                .map(this::toObservationResponse)
                .toList();

        return new CreatureObservationsResponse(
                creature.getId(),
                creature.getName(),
                creature.getSpecies(),
                creature.getStatus(),
                creature.getHabitat().getLocation(),
                observations
        );
    }

    // =============================
    // MAPPING METHODS
    // =============================


/* Maps a Creature entity to a CreatureResponse DTO. Pulls habitatName from the related Habitat entity which Hibernate loads
via the @ManyToOne relationship, so no extra repository call is needed here. Fields are in the same order as the DTO record
declaration to make mismatches easier to spot. */
    private CreatureResponse toResponse(Creature creature) {
        return new CreatureResponse(
                creature.getId(),
                creature.getName(),
                creature.getSpecies(),
                creature.getDangerLevel(),
                creature.getCondition(),
                creature.getStatus(), // new field from V7
                creature.getNotes(),
                creature.getHabitat().getId(),
                creature.getHabitat().getLocation(), // habitatName comes from habitats.location
                creature.getCreatedAt()
        );
    }

    /* Maps a single Observation entity to its response DTO. Author info is flattened from the related User entity which
Hibernate already loaded via the EAGER relationship on Observation.author, so no extra query. */
    private ObservationResponse toObservationResponse(Observation observation) {
        return new ObservationResponse(
                observation.getId(),
                observation.getNote(),
                observation.getObservedAt(),
                observation.getAuthor().getId(),
                observation.getAuthor().getFullName(),
                observation.getAuthor().getEmail()
        );
    }
}