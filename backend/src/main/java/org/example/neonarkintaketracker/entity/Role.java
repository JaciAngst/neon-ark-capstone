/* Role.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: JPA entity mapped to the roles lookup table. One row per access role (ADMIN/STAFF). Referenced by the user_roles
junction table to give users their access level via a many-to-many relationship. Storing roles in their own table instead of
as a string column on users gives referential integrity, supports adding/renaming roles without schema changes to users, and
matches the controlled-vocabulary pattern used in Project 3. Fulfills the role/access requirement for the GET /api/admin/users
route in Capstone Instructions. */

package org.example.neonarkintaketracker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // server-assigned PK, matches roles.id

    @Column(nullable = false, length = 30, unique = true)
    private String name; // ADMIN/STAFF, enforced unique at the DB layer too

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt; // DB sets this on insert via DEFAULT NOW(), Java never writes it
}