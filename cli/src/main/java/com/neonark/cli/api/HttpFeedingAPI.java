/* HttpFeedingAPI.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Concrete FeedingAPI implementation. Makes a real HTTP GET to the backend feeding route, parses the JSON array
into a list of FeedingResponse objects. Same HttpClient + Jackson setup as HttpCreatureAPI, but no shared state between
them, each gets its own instance to keep dependencies clear at the composition root. */

package com.neonark.cli.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neonark.cli.model.FeedingResponse;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class HttpFeedingAPI implements FeedingAPI {

    private final HttpClient http; // single shared client for connection pooling
    private final ObjectMapper json; // Jackson mapper with time module registered
    private final String baseUrl; // backend root, hardcoded for local dev

    public HttpFeedingAPI() {
        // build the client with a generous timeout, local dev backends sometimes lag on first call
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        // JavaTimeModule lets Jackson parse LocalTime fields from "HH:mm:ss" strings
        this.json = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.baseUrl = "http://localhost:8080";
    }

    /* GET /api/feedings?time={timeString}. Returns the parsed list. 400 from the backend means the time string was
    malformed or missing, surfaced as an IllegalArgumentException so the menu can show the backends specific message. */
    @Override
    public List<FeedingResponse> findFeedingsByTime(String timeString) {
        // url-encode the time string so colons in HH:MM dont break the query parameter
        // technically colon is allowed unencoded but encoding is safer across HTTP clients
        String encodedTime = URLEncoder.encode(timeString == null ? "" : timeString, StandardCharsets.UTF_8);
        String url = baseUrl + "/api/feedings?time=" + encodedTime; // build the full url for this request

        // construct the GET request, no body, no extra headers needed
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        // send synchronously, wrap network exceptions in RuntimeException
        HttpResponse<String> response = send(request);

        // 400 happens when the time is missing or malformed, backend returns a structured error body
        // pull the specific message and throw IllegalArgumentException so the menu can route it to a useful prompt
        if (response.statusCode() == 400) {
            throw new IllegalArgumentException(extractMessage(response));
        }
        // anything else outside 2xx is unexpected (500, network issue), surface as generic RuntimeException
        ensureOk(response, "Failed to load feedings at " + timeString);

        // parse the JSON array into a List<FeedingResponse>, Jackson handles the array-to-list conversion
        return parseList(response.body(), FeedingResponse.class);
    }

    // ---------- helpers (duplicated from HttpCreatureAPI for now, could be extracted later) ----------

    // sends a request, wraps checked exceptions so the calling method doesnt need to declare them
    private HttpResponse<String> send(HttpRequest request) {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new RuntimeException("Network error: " + e.getMessage(), e);
        }
    }

    // throws if response isnt 2xx, with the backend message extracted for context
    private void ensureOk(HttpResponse<String> response, String contextMessage) {
        int code = response.statusCode();
        if (code < 200 || code >= 300) {
            throw new RuntimeException(contextMessage + ": HTTP " + code + " - " + extractMessage(response));
        }
    }

    // pulls "message" field from a structured error response, falls back to raw body if parsing fails
    private String extractMessage(HttpResponse<String> response) {
        try {
            Map<?, ?> body = json.readValue(response.body(), Map.class);
            Object message = body.get("message");
            return message != null ? message.toString() : response.body();
        } catch (Exception e) {
            return response.body();
        }
    }

    // parses a JSON array into a List of the given element type, used by the find method
    private <T> List<T> parseList(String body, Class<T> elementType) {
        try {
            return json.readValue(body,
                    json.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse server response: " + e.getMessage(), e);
        }
    }
}