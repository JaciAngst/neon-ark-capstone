/* AdminUserService.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Service layer for the admin user listing. Wraps the AdminUserAPI for the menu. Thin pass-through since the
backend returns the exact shape the menu needs to display. */

package com.neonark.cli.service;

import com.neonark.cli.api.AdminUserAPI;
import com.neonark.cli.model.UserAdmin;

import java.util.List;

public class AdminUserService {

    private final AdminUserAPI api; // injected at construction

    public AdminUserService(AdminUserAPI api) {
        this.api = api; // standard constructor injection
    }

    /* Returns the full user list with roles flattened. No auth checks, no filtering, the backend handles all of it. */
    public List<UserAdmin> listAllUsers() {
        return api.getAllUsers(); // delegate straight to HTTP
    }
}