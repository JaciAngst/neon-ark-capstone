/* FeedingService.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Business logic for feeding schedule queries. Backs the GET /api/feedings?time=HH:MM route by parsing the time
query parameter, fetching active schedules at that time, and mapping rows to FeedingResponse DTOs. Time parsing failures
throw BadRequestException so the global handler returns a clean 400 with the specific format hint, rather than letting a
DateTimeParseException bubble up as a 500. Empty results are a normal state (no creatures scheduled at this time) and
return 200 with an empty list at the controller level. */

package org.example.neonarkintaketracker.service;

import org.example.neonarkintaketracker.dto.FeedingResponse;
import org.example.neonarkintaketracker.entity.FeedingSchedule;
import org.example.neonarkintaketracker.exception.BadRequestException;
import org.example.neonarkintaketracker.repository.FeedingScheduleRepository;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class FeedingService {

    private final FeedingScheduleRepository feedingScheduleRepository; // data access for feeding_schedules

    /* Strict HH:MM formatter (no seconds, leading zeros required for single-digit hours like 08:00). The spec specifies
    HH:MM exactly, so we reject 8:00 or 08:00:00 even though Postgres TIME could accept them, to keep the contract narrow. */
    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    public FeedingService(FeedingScheduleRepository feedingScheduleRepository) {
        this.feedingScheduleRepository = feedingScheduleRepository;
    }

    /* Finds all active feeding schedules at the given time string. Parses HH:MM into LocalTime, throws BadRequestException
    with a specific message on parse failure, then delegates to the repository derived query. Maps each row through
    toResponse() to flatten creature and habitat info into the DTO shape the CLI expects. */
    public List<FeedingResponse> findFeedingsByTime(String timeString) {

        // Reject null and blank early so the message is specific rather than getting a NullPointerException downstream
        if (timeString == null || timeString.isBlank()) {
            throw new BadRequestException("Time parameter is required, expected format HH:MM");
        }

        LocalTime parsedTime;
        try {
            parsedTime = LocalTime.parse(timeString.trim(), HHMM);
        } catch (DateTimeParseException ex) {
            // Caught here instead of letting it bubble, so the API returns 400 with a useful hint rather than 500
            throw new BadRequestException("Invalid time format '" + timeString + "', expected HH:MM (e.g. 08:00)");
        }

        return feedingScheduleRepository.findByFeedTimeAndIsActiveTrue(parsedTime)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /* Maps a single FeedingSchedule entity to FeedingResponse. Pulls creature name and habitat location through the
    relationships Hibernate already loaded via the EAGER fetch on FeedingSchedule.creature. */
    private FeedingResponse toResponse(FeedingSchedule schedule) {
        return new FeedingResponse(
                schedule.getId(),
                schedule.getCreature().getId(),
                schedule.getCreature().getName(),
                schedule.getCreature().getHabitat().getLocation(),
                schedule.getFeedTime()
        );
    }
}