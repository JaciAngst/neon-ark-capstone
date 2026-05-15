/* FeedingScheduleRepository.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Spring Data JPA repository for the FeedingSchedule entity. Extends JpaRepository<FeedingSchedule, Long> to inherit
save/findById/findAll/deleteById and the rest of the standard CRUD surface, plus paging and sorting variants. Adds a derived
query method findByFeedTimeAndIsActiveTrue to serve the time-based feeding lookup, filtered to active schedules only, which
is what the GET /api/feedings?time=HH:MM route needs. */

package org.example.neonarkintaketracker.repository;

import org.example.neonarkintaketracker.entity.FeedingSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface FeedingScheduleRepository extends JpaRepository<FeedingSchedule, Long> {

    /* Derived query: SELECT * FROM feeding_schedules WHERE feed_time = ? AND is_active = true. Returns only the active
    schedules matching the requested time, which is the operational filter the capstone feeding route needs (paused
    schedules shouldnt show up in todays feeding checklist). */
    List<FeedingSchedule> findByFeedTimeAndIsActiveTrue(LocalTime feedTime);
}