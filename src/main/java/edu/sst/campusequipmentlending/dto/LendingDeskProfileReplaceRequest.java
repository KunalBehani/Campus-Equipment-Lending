package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/**
 * Request DTO for full replacement (PUT) of a {@code LendingDeskProfile}.
 */
public record LendingDeskProfileReplaceRequest(
        @NotBlank(message = "deskName is required")
        String deskName,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email,

        @NotBlank(message = "equipmentSummary is required")
        String equipmentSummary,

        @NotNull(message = "tags are required")
        @NotEmpty(message = "tags must contain at least one tag")
        Set<@NotBlank(message = "tag must not be blank") String> tags
) {
}
