/* HttpAdminUserAPI.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Concrete AdminUserAPI implementation. Makes a real HTTP GET to the admin user list route, parses the JSON
array into a list of UserAdmin objects. No auth, no path variables, simplest of the three HTTP APIs in this CLI. */

package com.neonark.cli.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neonark.cli.model.UserAdmin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class HttpAdminUserAPI implements AdminUserAPI {

    private final HttpClient http; // single shared client for connection pooling
    private final ObjectMapper json; // Jackson mapper for JSON parsing
    private final String baseUrl; // backend root, hardcoded for local dev

    public HttpAdminUserAPI() {
        // standard client with timeout for local dev
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        // time module not strictly needed since UserAdmin has no time fields, but registered for consistency
        this.json = new ObjectMapper()
                .registerModule(new JavaTimeModule());
        this.baseUrl = "http://localhost:8080";
    }

    /* GET /api/admin/users. Always returns 200 in this auth-less implementation. */
    @Override
    public List<UserAdmin> getAllUsers() {
        // build the GET request, simplest possible call, no params no body
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/admin/users"))
                .GET()
                .build();

        // send and check the response
        HttpResponse<String> response = send(request);
        ensureOk(response, "Failed to load users");

        // parse the JSON array into a List<UserAdmin>
        return parseList(response.body(), UserAdmin.class);
    }

    // ---------- helpers (same pattern as the other HTTP APIs) ----------

    // sends the request and wraps any network exception
    private HttpResponse<String> send(HttpRequest request) {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new RuntimeException("Network error: " + e.getMessage(), e);
        }
    }

    // throws on non-2xx with the backends error message
    private void ensureOk(HttpResponse<String> response, String contextMessage) {
        int code = response.statusCode();
        if (code < 200 || code >= 300) {
            throw new RuntimeException(contextMessage + ": HTTP " + code + " - " + extractMessage(response));
        }
    }

    // extracts "message" field from structured error response
    private String extractMessage(HttpResponse<String> response) {
        try {
            Map<?, ?> body = json.readValue(response.body(), Map.class);
            Object message = body.get("message");
            return message != null ? message.toString() : response.body();
        } catch (Exception e) {
            return response.body();
        }
    }

    // parses a JSON array into a List of the given element type
    private <T> List<T> parseList(String body, Class<T> elementType) {
        try {
            return json.readValue(body,
                    json.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse server response: " + e.getMessage(), e);
        }
    }
}