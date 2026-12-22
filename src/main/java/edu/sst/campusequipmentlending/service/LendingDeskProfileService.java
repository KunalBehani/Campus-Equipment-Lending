package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Service layer for managing {@link LendingDeskProfile} records.
 */
@Service
@Transactional(readOnly = true)
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profileRepository;

    public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        String normalizedEmail = request.email().trim();
        ensureEmailAvailable(normalizedEmail, null);

        LendingDeskProfile profile = new LendingDeskProfile(
                request.deskName().trim(),
                normalizedEmail,
                request.equipmentSummary().trim(),
                normalizeTags(request.tags())
        );

        return toResponse(profileRepository.save(profile));
    }

    public List<LendingDeskProfileResponse> findAll() {
        return profileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = findOrThrow(id);
        String normalizedEmail = request.email().trim();
        ensureEmailAvailable(normalizedEmail, id);

        profile.setDeskName(request.deskName().trim());
        profile.setEmail(normalizedEmail);
        profile.setEquipmentSummary(request.equipmentSummary().trim());
        profile.setTags(normalizeTags(request.tags()));

        return toResponse(profileRepository.save(profile));
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = findOrThrow(id);

        if (request.deskName() != null) {
            profile.setDeskName(requireNonBlank(request.deskName(), "deskName"));
        }
        if (request.email() != null) {
            String normalizedEmail = requireNonBlank(request.email(), "email");
            ensureEmailAvailable(normalizedEmail, id);
            profile.setEmail(normalizedEmail);
        }
        if (request.equipmentSummary() != null) {
            profile.setEquipmentSummary(requireNonBlank(request.equipmentSummary(), "equipmentSummary"));
        }
        if (request.tags() != null) {
            if (request.tags().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tags must contain at least one tag");
            }
            profile.setTags(normalizeTags(request.tags()));
        }

        return toResponse(profileRepository.save(profile));
    }

    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "tag");
        return profileRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private LendingDeskProfile findOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Contact email already exists: " + email
                );
            }
        });
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    static Set<String> normalizeTags(Set<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : tags) {
            normalized.add(requireNonBlank(tag, "tag"));
        }
        return normalized;
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(
                profile.getId(),
                profile.getDeskName(),
                profile.getEmail(),
                profile.getEquipmentSummary(),
                Set.copyOf(profile.getTags())
        );
    }
}
