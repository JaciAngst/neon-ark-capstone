/* FeedingResponse.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Client-side representation of one feeding schedule row from the backends FeedingResponse DTO. Returned by
GET /api/feedings?time=HH:MM as elements in a JSON array. Each row flattens the creature and habitat info into scalar
fields so the CLI can render the operational checklist directly. Plain class with getters/setters for Jackson. */

package com.neonark.cli.model;

import java.time.LocalTime;

public class FeedingResponse {

    private Long feedingId; // PK of the feeding_schedules row
    private Long creatureId; // FK to creatures.id, the creature being fed
    private String creatureName; // resolved from creatures.name for display
    private String habitatName; // resolved from habitats.location, tells staff where to go
    private LocalTime feedTime; // the scheduled feeding time, echoed back from the query

    // no-args constructor required by Jackson, fields filled in through setters
    public FeedingResponse() {
    }

    // getters
    public Long getFeedingId() { return feedingId; }
    public Long getCreatureId() { return creatureId; }
    public String getCreatureName() { return creatureName; }
    public String getHabitatName() { return habitatName; }
    public LocalTime getFeedTime() { return feedTime; }

    // setters used by Jackson when deserializing
    public void setFeedingId(Long feedingId) { this.feedingId = feedingId; }
    public void setCreatureId(Long creatureId) { this.creatureId = creatureId; }
    public void setCreatureName(String creatureName) { this.creatureName = creatureName; }
    public void setHabitatName(String habitatName) { this.habitatName = habitatName; }
    public void setFeedTime(LocalTime feedTime) { this.feedTime = feedTime; }
}