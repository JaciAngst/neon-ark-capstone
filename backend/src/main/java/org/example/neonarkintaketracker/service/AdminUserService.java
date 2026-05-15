/* AdminUserService.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Business logic for the admin user listing. Backs the GET /api/admin/users route, which the spec describes as a
governance/oversight endpoint for verifying who has system access and what roles they hold. Returns every user with their
role names flattened from the many-to-many relationship into a List<String>, so the CLI can render the access summary in
a single table row per user. The capstone marks 401/403 as optional ("if auth is implemented"), and this implementation
skips auth entirely per the project plan, so the service always returns the full user list. */

package org.example.neonarkintaketracker.service;

import org.example.neonarkintaketracker.dto.UserAdminResponse;
import org.example.neonarkintaketracker.entity.Role;
import org.example.neonarkintaketracker.entity.User;
import org.example.neonarkintaketracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepository; // data access for users (junction read happens via the @ManyToMany)

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /* Returns all users in the system as UserAdminResponse DTOs, with roles flattened from the @ManyToMany relationship.
    Used by the admin route to show the full access roster. No filtering or pagination yet, the spec doesnt require it and
    Neon Ark currently has a small user count. */
    public List<UserAdminResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /* Maps a User entity to its admin response DTO. The roles set on the entity is loaded eagerly (FetchType.EAGER on
    User.roles), so calling .stream().map(Role::getName) here does not trigger an extra query per user. Sorting the role
    names alphabetically keeps the output stable across requests, which matters for any client that diffs responses. */
    private UserAdminResponse toResponse(User user) {
        List<String> roleNames = user.getRoles()
                .stream()
                .map(Role::getName)
                .sorted()
                .toList();

        return new UserAdminResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getUsername(),
                roleNames
        );
    }
}