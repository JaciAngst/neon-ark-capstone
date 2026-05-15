/* AdminUserAPI.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Interface for the admin user-listing route. One method, since the backend exposes one read-only governance
endpoint. Service layer depends on the interface so a mock can be plugged in for testing. */

package com.neonark.cli.api;

import com.neonark.cli.model.UserAdmin;

import java.util.List;

public interface AdminUserAPI {

    // maps to GET /api/admin/users, returns the full user list with roles flattened
    // no auth in this implementation, the backend always returns the full list
    List<UserAdmin> getAllUsers();
}