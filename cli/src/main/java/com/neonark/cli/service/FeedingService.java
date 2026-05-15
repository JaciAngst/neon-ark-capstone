/* FeedingService.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Service layer for feeding queries. One method, since the backend exposes one feeding route. Holds onto the API
reference and exposes a domain-level method to the menu. Pass-through to the API for now, would grow if the CLI ever
needed to combine feeding data with other sources before display. */

package com.neonark.cli.service;

import com.neonark.cli.api.FeedingAPI;
import com.neonark.cli.model.FeedingResponse;

import java.util.List;

public class FeedingService {

    private final FeedingAPI api; // injected at construction

    public FeedingService(FeedingAPI api) {
        this.api = api; // standard constructor injection
    }

    /* Finds active feedings at the given time. Throws IllegalArgumentException if the time is malformed (passed up from
    the API layer which converts the backends 400 response). */
    public List<FeedingResponse> findFeedingsAt(String timeString) {
        return api.findFeedingsByTime(timeString); // delegate to HTTP
    }
}