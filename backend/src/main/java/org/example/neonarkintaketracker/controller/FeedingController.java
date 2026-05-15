/* FeedingController.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: REST controller for feeding-related routes. Currently hosts a single endpoint, GET /api/feedings?time=HH:MM, which
returns the active feeding schedules at the requested time of day so staff can pull up todays feeding checklist from the
CLI. Time parsing and validation happen in FeedingService, so this controller stays thin and just translates the service
result into a 200 OK with the JSON list. Invalid time strings become 400 via BadRequestException through the global handler.
Fulfills the routing for Capstone Route #7. */

package org.example.neonarkintaketracker.controller;

import org.example.neonarkintaketracker.dto.FeedingResponse;
import org.example.neonarkintaketracker.service.FeedingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/feedings")
public class FeedingController {

    private final FeedingService feedingService; // service handles parsing, validation, mapping

    public FeedingController(FeedingService feedingService) {
        this.feedingService = feedingService;
    }

    /* GET /api/feedings?time=HH:MM — returns the active feeding schedules at the given time, one row per creature scheduled
    at that time. The time parameter is required by the service (null/blank throws BadRequestException). Empty results are a
    valid state (no feedings at this time) and return 200 with an empty array. Status codes:
      200 OK         — query parsed and executed, returns list (may be empty)
      400 Bad Request — time param missing, blank, or not in HH:MM format
    The @RequestParam(required = false) lets us pass null through to the service so the service controls the error message,
    rather than Spring rejecting the request with a generic "required parameter missing" message. */
    @GetMapping
    public ResponseEntity<List<FeedingResponse>> getFeedingsByTime(
            @RequestParam(name = "time", required = false) String time) {

        List<FeedingResponse> feedings = feedingService.findFeedingsByTime(time);
        return ResponseEntity.ok(feedings);
    }
}