/* FeedingSchedule.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: JPA entity mapped to the feeding_schedules table. One row per creature per feeding time. A creature with two daily
feedings (e.g. 08:00 and 16:00) gets two rows, not one row with a list, which keeps the table in 1NF and lets the time-based
query filter cleanly by a single column. Uses @ManyToOne for the creature reference so the service can pull the creature
name into the response DTO without a manual lookup. is_active supports pausing a schedule without losing history.
Fulfills the feeding schedule requirement for the GET /api/feedings?time=HH:MM route in Capstone Instructions. */

package org.example.neonarkintaketracker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "feeding_schedules")
public class FeedingSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // server-assigned PK, matches feeding_schedules.id

    /* Many feeding rows to one creature. EAGER because the time-based query returns rows with creature info in every
    response, so lazy-loading would force a second query per row. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "creature_id", nullable = false)
    private Creature creature; // matches feeding_schedules.creature_id, the creature being fed

    @Column(name = "feed_time", nullable = false)
    private LocalTime feedTime; // matches feeding_schedules.feed_time, time-of-day only (no date), Postgres TIME type

    @Column(name = "is_active", nullable = false)
    private Boolean isActive; // matches feeding_schedules.is_active, false means schedule paused but not deleted

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt; // DB sets via DEFAULT NOW(), Java never writes it
}