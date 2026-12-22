package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.Set;

/**
 * Request DTO for partial update (PATCH) of an {@code EquipmentItem}.
 * Omitted or explicitly null fields are ignored and preserve the existing value.
 */
public record EquipmentItemPatchRequest(
        String assetName,

        String description,

        Set<@NotBlank(message = "tag must not be blank") String> tags,

        @Positive(message = "ownerId must be positive")
        Long ownerId
) {
}
