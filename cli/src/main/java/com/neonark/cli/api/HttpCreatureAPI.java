/* HttpCreatureAPI.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Concrete CreatureAPI implementation that makes real HTTP calls to the running Spring Boot backend. Uses
java.net.http.HttpClient (built into Java 11+, no dependency) for the wire protocol and Jackson for JSON serialization
and deserialization. Each method builds a request, sends it synchronously, checks the HTTP status code, parses the body
into the appropriate Java type, and returns. Maps HTTP errors to specific exceptions: 404 -> IllegalArgumentException,
409 -> ConflictException, other 4xx/5xx -> RuntimeException with the backends error message. */

package com.neonark.cli.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neonark.cli.model.Creature;
import com.neonark.cli.service.ConflictException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HttpCreatureAPI implements CreatureAPI {

    /* Single HttpClient shared across all requests. Building one per request is wasteful, the client maintains
    connection pools internally. Timeout is set generously since local dev backends can be slow on first request. */
    private final HttpClient http;

    /* Single ObjectMapper, similar reuse rationale. Mapper is expensive to build, cheap to reuse, and thread-safe.
    JavaTimeModule registered so LocalDateTime fields on Creature parse correctly from JSON strings. */
    private final ObjectMapper json;

    /* Base URL for the backend. Hardcoded for now since the backend is local, but could be moved to a config file or
    constructor parameter if the CLI ever needs to point at different environments (dev/staging/prod). */
    private final String baseUrl;

    public HttpCreatureAPI() {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.json = new ObjectMapper()
                .registerModule(new JavaTimeModule())   // so LocalDateTime fields parse from ISO strings
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // keep dates in ISO format on outgoing JSON
        this.baseUrl = "http://localhost:8080";
    }

    /* GET /api/creatures. Returns the parsed list. Backend returns 200 with a JSON array, no error path expected here
    other than the network being down. */
    @Override
    public List<Creature> getAllCreatures() {
        HttpResponse<String> response = send(buildGet("/api/creatures"));
        ensureOk(response, "Failed to load creatures");
        return parseList(response.body(), Creature.class);
    }

    /* GET /api/creatures/{id}. 404 means the creature id doesnt exist -> IllegalArgumentException so the menu can
    surface a "not found" message. */
    @Override
    public Creature getCreatureById(Long id) {
        HttpResponse<String> response = send(buildGet("/api/creatures/" + id));
        if (response.statusCode() == 404) {
            throw new IllegalArgumentException("Creature not found with id: " + id);
        }
        ensureOk(response, "Failed to load creature " + id);
        return parse(response.body(), Creature.class);
    }

    /* POST /api/creatures. Sends the Creature as JSON (Jackson serializes it). Backend returns 201 Created with the
    saved creature. */
    @Override
    public Creature createCreature(Creature toCreate) {
        String body = toJson(toCreate);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/creatures"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = send(request);
        if (response.statusCode() != 201) {
            throw new RuntimeException("Failed to create creature: " + extractMessage(response));
        }
        return parse(response.body(), Creature.class);
    }

    /* PUT /api/creatures/{id}/name. Returns a Map of the rename response (id, oldName, newName, habitatName). */
    @Override
    public Object renameCreature(Long id, String newName) {
        Map<String, String> payload = new HashMap<>();
        payload.put("newName", newName);
        String body = toJson(payload);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/creatures/" + id + "/name"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = send(request);

        if (response.statusCode() == 404) {
            throw new IllegalArgumentException("Creature not found with id: " + id);
        }
        if (response.statusCode() == 409) {
            throw new ConflictException(extractMessage(response));
        }
        ensureOk(response, "Failed to rename creature " + id);
        return parse(response.body(), Map.class);
    }

    /* DELETE /api/creatures/{id}. Soft delete, returns the creature with status=REMOVED. */
    @Override
    public Creature softDeleteCreature(Long id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/creatures/" + id))
                .DELETE()
                .build();
        HttpResponse<String> response = send(request);

        if (response.statusCode() == 404) {
            throw new IllegalArgumentException("Creature not found with id: " + id);
        }
        ensureOk(response, "Failed to delete creature " + id);
        return parse(response.body(), Creature.class);
    }

    /* GET /api/creatures/{id}/observations. Returns the full response as a Map for the menu to read fields out of. */
    @Override
    public Object getCreatureWithObservations(Long id) {
        HttpResponse<String> response = send(buildGet("/api/creatures/" + id + "/observations"));
        if (response.statusCode() == 404) {
            throw new IllegalArgumentException("Creature not found with id: " + id);
        }
        ensureOk(response, "Failed to load observations for creature " + id);
        return parse(response.body(), Map.class);
    }

    // ---------- helpers ----------

    /* Builds a basic GET request, no body. Used by the simple read endpoints. */
    private HttpRequest buildGet(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .GET()
                .build();
    }

    /* Sends a request and wraps any IOException or InterruptedException as RuntimeException, so callers dont have to
    declare checked exceptions everywhere. The CLI service layer catches RuntimeException at a higher level. */
    private HttpResponse<String> send(HttpRequest request) {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new RuntimeException("Network error: " + e.getMessage(), e);
        }
    }

    /* Checks for a 2xx status code, otherwise throws with the backends error message extracted from the response body. */
    private void ensureOk(HttpResponse<String> response, String contextMessage) {
        int code = response.statusCode();
        if (code < 200 || code >= 300) {
            throw new RuntimeException(contextMessage + ": HTTP " + code + " - " + extractMessage(response));
        }
    }

    /* Extracts the "message" field from a JSON error body. Backend always returns errors as {status, message, timestamp}
    so this just pulls the message field. Falls back to the raw body if parsing fails (e.g. for an HTML 500 page). */
    private String extractMessage(HttpResponse<String> response) {
        try {
            Map<?, ?> body = json.readValue(response.body(), Map.class);
            Object message = body.get("message");
            return message != null ? message.toString() : response.body();
        } catch (Exception e) {
            return response.body();
        }
    }

    /* Parses a JSON string into a single object of the given type. */
    private <T> T parse(String body, Class<T> type) {
        try {
            return json.readValue(body, type);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse server response: " + e.getMessage(), e);
        }
    }

    /* Parses a JSON array into a List of the given element type. */
    private <T> List<T> parseList(String body, Class<T> elementType) {
        try {
            return json.readValue(body,
                    json.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse server response: " + e.getMessage(), e);
        }
    }

    /* Serializes a Java object to a JSON string for outgoing request bodies. */
    private String toJson(Object obj) {
        try {
            return json.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize request body: " + e.getMessage(), e);
        }
    }
}