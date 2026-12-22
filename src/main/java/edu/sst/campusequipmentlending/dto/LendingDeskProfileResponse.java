package edu.sst.campusequipmentlending.dto;

import java.util.Set;

/**
 * Response DTO representing a {@code LendingDeskProfile}.
 */
public record LendingDeskProfileResponse(
        Long id,
        String deskName,
        String email,
        String equipmentSummary,
        Set<String> tags
) {
}
