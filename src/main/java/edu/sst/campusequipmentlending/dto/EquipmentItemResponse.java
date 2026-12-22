package edu.sst.campusequipmentlending.dto;

import java.util.Set;

/**
 * Response DTO representing an {@code EquipmentItem}.
 */
public record EquipmentItemResponse(
        Long id,
        String assetName,
        String description,
        Set<String> tags,
        Long ownerId
) {
}
