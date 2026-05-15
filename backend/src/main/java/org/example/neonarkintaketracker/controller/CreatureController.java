package org.example.neonarkintaketracker.controller;

import org.example.neonarkintaketracker.dto.CreatureRequest;
import org.example.neonarkintaketracker.dto.CreatureResponse;
import org.example.neonarkintaketracker.service.CreatureService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.neonarkintaketracker.exception.NotFoundException;
import org.example.neonarkintaketracker.dto.CreatureObservationsResponse;
import org.example.neonarkintaketracker.dto.CreatureRenameRequest;
import org.example.neonarkintaketracker.dto.CreatureRenameResponse;

import java.util.List;

/**
 * REST Controller for Creature endpoints.
 *
 * Handles HTTP requests and delegates business logic to CreatureService.
 * This layer is responsible for:
 *   - Defining routes (URL paths + HTTP methods)
 *   - Triggering validation on incoming DTOs
 *   - Returning correct HTTP status codes
 *
 * The controller never talks to the repository directly.
 * The controller never contains business logic.
 *
 * Endpoints:
 *   GET  /api/creatures      → list all creatures
 *   GET  /api/creatures/{id} → get one creature by ID
 *   POST /api/creatures      → create a new creature
 */
@RestController
@RequestMapping("/api/creatures")
public class CreatureController {

    // Service layer handles all business logic
    private final CreatureService service;

    /**
     * Constructor-based Dependency Injection.
     * Spring automatically provides the CreatureService instance.
     */
    public CreatureController(CreatureService service) {
        this.service = service;
    }

    // =============================
    // READ OPERATIONS
    // =============================

    /**
     * GET /api/creatures
     * Returns all creatures as a JSON array.
     *
     * Status codes:
     *   200 OK — success, returns list (may be empty)
     */
    @GetMapping
    public ResponseEntity<List<CreatureResponse>> getAllCreatures() {

        // Delegate to service, which returns DTOs (not entities)
        List<CreatureResponse> creatures = service.getAllCreatures();

        // Return 200 OK with JSON body
        return ResponseEntity.ok(creatures);
    }

    /**
     * GET /api/creatures/{id}
     * Returns one creature by its database ID.
     *
     * @param id — pulled from the URL path (e.g., /api/creatures/7)
     *
     * Status codes:
     *   200 OK        — creature found
     *   404 Not Found — no creature with that ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CreatureResponse> getCreatureById(@PathVariable Long id) {

        // Service returns Optional — may or may not find a match
        // If not found, throw NotFoundException so GlobalExceptionHandler returns
        // a consistent error response (not an empty 404)
        CreatureResponse creature = service.getCreatureById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Creature not found with id: " + id));

        return ResponseEntity.ok(creature);
    }

    // =============================
    // CREATE OPERATIONS
    // =============================

    /**
     * POST /api/creatures
     * Creates a new creature from the JSON request body.
     *
     * @param request — validated DTO mapped from incoming JSON
     * @Valid triggers Bean Validation annotations on CreatureRequest
     *
     * Status codes:
     *   201 Created    — creature successfully saved
     *   400 Bad Request — validation failed (missing/invalid fields)
     *   404 Not Found  — habitatId references a habitat that doesn't exist
     */
    @PostMapping
    public ResponseEntity<CreatureResponse> createCreature(
            @Valid @RequestBody CreatureRequest request) {

        // Service handles habitat lookup, entity mapping, and saving
        CreatureResponse created = service.createCreature(request);

        // Return 201 Created with the saved creature as JSON
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // =============================
    // UPDATE OPERATIONS
    // =============================

    /* PUT /api/creatures/{id}/name — renames a creature. The new name is in the request body, the id is in the URL path.
    @Valid triggers validation on CreatureRenameRequest (@NotBlank on newName). Status codes:
      200 OK — rename succeeded
      400 Bad Request — validation failed on newName (blank, too long, etc.)
      404 Not Found — creature id does not exist
      409 Conflict  — newName already exists in this habitat (UNIQUE constraint)
    The CLI is responsible for showing the confirm prompt before calling this route, per the spec. */
    @PutMapping("/{id}/name")
    public ResponseEntity<CreatureRenameResponse> renameCreature(
            @PathVariable Long id,
            @Valid @RequestBody CreatureRenameRequest request) {

        CreatureRenameResponse response = service.renameCreature(id, request);
        return ResponseEntity.ok(response);
    }

    // =============================
    // DELETE OPERATIONS
    // =============================

    /* DELETE /api/creatures/{id} — soft-deletes a creature by setting status=REMOVED. The row remains in the DB so audit
    history and observations stay intact, but the creature disappears from the default GET /api/creatures listing. Status codes:
      200 OK — status changed to REMOVED (or already was REMOVED, idempotent)
      404 Not Found — creature id does not exist
      409 Conflict — delete blocked by a business rule (not implemented yet, see service notes)
    The CLI is responsible for the confirm prompt before calling. */
    @DeleteMapping("/{id}")
    public ResponseEntity<CreatureResponse> softDeleteCreature(@PathVariable Long id) {
        CreatureResponse response = service.softDeleteCreature(id);
        return ResponseEntity.ok(response);
    }

    // =============================
    // OBSERVATIONS
    // =============================

    /* GET /api/creatures/{id}/observations — returns the creature plus its full observation history, newest-first.
    An empty observation list is a valid state and still returns 200 with an empty array. Status codes:
      200 OK — creature found, observations list returned (may be empty)
      404 Not Found — creature id does not exist
    The list shape is defined by CreatureObservationsResponse, which nests ObservationResponse rows inside. */
    @GetMapping("/{id}/observations")
    public ResponseEntity<CreatureObservationsResponse> getCreatureWithObservations(@PathVariable Long id) {
        CreatureObservationsResponse response = service.getCreatureWithObservations(id);
        return ResponseEntity.ok(response);
    }
}