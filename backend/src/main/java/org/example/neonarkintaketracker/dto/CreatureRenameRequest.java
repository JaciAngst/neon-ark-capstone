/* CreatureRenameRequest.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Incoming DTO for the rename route PUT /api/creatures/{id}/name. Carries a single field, newName, which is the
replacement value the client wants applied to the creature record. Bean Validation rules enforce that newName is present
and non-blank so the controller can return 400 before any business logic runs. The creature id comes from the URL path,
not this body, which is why no id field appears here. Fulfills the rename input requirement for Capstone Route #4. */

package org.example.neonarkintaketracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatureRenameRequest(
        @NotBlank(message = "New name is required")
        @Size(max = 120, message = "Name must be 120 characters or fewer")
        String newName  // replacement value for creatures.name, validated before any service call
) {}