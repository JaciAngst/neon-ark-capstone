/* UserAdminResponse.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Outgoing DTO for the GET /api/admin/users route. Carries identity fields (fullName, email, phone) plus a roles
list flattened to plain role names so the CLI can display the access summary without nested objects. Username is included
but optional, reflecting the DB column being nullable. The roles list always contains at least one entry since users
without role assignments are an inconsistent system state, not an expected case. Fulfills the response shape requirement
for Capstone Route #8. */

package org.example.neonarkintaketracker.dto;

import java.util.List;

public record UserAdminResponse(
        Long id,                // user PK, matches users.id
        String fullName,        // matches users.full_name
        String email,           // matches users.email, natural identifier
        String phone,           // matches users.phone, may be null
        String username,        // matches users.username, may be null
        List<String> roles      // role names from the user_roles -> roles join, e.g. ["ADMIN", "STAFF"]
) {}
