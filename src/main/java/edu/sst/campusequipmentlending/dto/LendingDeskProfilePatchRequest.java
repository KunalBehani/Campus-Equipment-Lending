package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

/**
 * Request DTO for partial update (PATCH) of a {@code LendingDeskProfile}.
 * Omitted or explicitly null fields are ignored and preserve the existing value.
 */
public record LendingDeskProfilePatchRequest(
        String deskName,

        @Email(message = "email must be a valid email address")
        String email,

        String equipmentSummary,

        Set<@NotBlank(message = "tag must not be blank") String> tags
) {
}
