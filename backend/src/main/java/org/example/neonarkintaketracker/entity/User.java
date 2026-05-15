/* User.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: JPA entity mapped to the users table. One row per person with access to Neon Ark. Holds identity fields (full_name,
email, phone, username) plus a many-to-many association to Role through the user_roles junction table. JPA owns the junction
read/write via the @ManyToMany annotation, so theres no separate UserRole entity, the join table is managed declaratively.
Email is the natural identifier outside the DB-generated id and is enforced unique at both the entity and DB layer.
Fulfills the user identity requirement for the GET /api/admin/users route in Capstone Instructions. */

package org.example.neonarkintaketracker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // server-assigned PK, matches users.id

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName; // matches users.full_name, required, used in admin display

    @Column(nullable = false, length = 180, unique = true)
    private String email; // matches users.email, natural identifier, unique enforced at DB layer too

    @Column(length = 40)
    private String phone; // matches users.phone, optional, displayed in admin route

    @Column(length = 60)
    private String username; // matches users.username, optional, reserved for future auth

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt; // DB sets via DEFAULT NOW(), Java never writes it

    /* Many-to-many to Role via the user_roles junction table. @JoinTable tells JPA exactly which junction columns map to
    which side, so the relationship reads cleanly without needing a dedicated UserRole entity. FetchType.EAGER because the
    admin route always needs roles in the response, so lazy-loading would just force a second query every time. Set instead
    of List because role membership is by-value: a user either has a role or doesnt, duplicates are meaningless. */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>(); // initialized to empty set to avoid NPE on new User objects
}