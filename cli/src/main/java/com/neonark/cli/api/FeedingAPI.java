/* FeedingAPI.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Interface for feeding-related backend calls. One method for the one capstone feeding route. Service layer
depends on this interface so a mock client could be swapped in for testing without touching the menu code. */

package com.neonark.cli.api;

import com.neonark.cli.model.FeedingResponse;

import java.util.List;

public interface FeedingAPI {

    // maps to GET /api/feedings?time=HH:MM, returns active schedules at that time, may be empty
    // backend validates the time string format, throws on 400 / network errors
    List<FeedingResponse> findFeedingsByTime(String timeString);
}