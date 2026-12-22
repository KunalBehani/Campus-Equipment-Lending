package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

/**
 * Request DTO for full replacement (PUT) of an {@code EquipmentItem}.
 */
public record EquipmentItemReplaceRequest(
        @NotBlank(message = "assetName is required")
        String assetName,

        @NotBlank(message = "description is required")
        String description,

        @NotNull(message = "tags are required")
        @NotEmpty(message = "tags must contain at least one tag")
        Set<@NotBlank(message = "tag must not be blank") String> tags,

        @NotNull(message = "ownerId is required")
        @Positive(message = "ownerId must be positive")
        Long ownerId
) {
}
