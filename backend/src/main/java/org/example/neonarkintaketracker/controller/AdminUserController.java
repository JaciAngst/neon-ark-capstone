/* AdminUserController.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: REST controller for the admin user listing route. Single endpoint, GET /api/admin/users, returns every user with
their role names flattened for governance/oversight viewing. The capstone marks 401/403 as optional, and this implementation
skips auth entirely per the project plan, so the route is unauthenticated and always returns the full user list.
Fulfills the routing for Capstone Route #8. */

package org.example.neonarkintaketracker.controller;

import org.example.neonarkintaketracker.dto.UserAdminResponse;
import org.example.neonarkintaketracker.service.AdminUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService; // service does the user-to-DTO mapping

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /* GET /api/admin/users — returns the full list of users with their roles. Status codes:
      200 OK — list returned (always succeeds in this auth-less implementation, may be empty if no users seeded) */
    @GetMapping
    public ResponseEntity<List<UserAdminResponse>> getAllUsers() {
        List<UserAdminResponse> users = adminUserService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}