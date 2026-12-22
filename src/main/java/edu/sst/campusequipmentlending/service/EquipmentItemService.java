package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

/**
 * Service layer for managing {@link EquipmentItem} records.
 */
@Service
@Transactional(readOnly = true)
public class EquipmentItemService {

    private final EquipmentItemRepository itemRepository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(
            EquipmentItemRepository itemRepository,
            LendingDeskProfileRepository profileRepository
    ) {
        this.itemRepository = itemRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        LendingDeskProfile owner = findOwnerOrThrow(request.ownerId());

        EquipmentItem item = new EquipmentItem(
                request.assetName().trim(),
                request.description().trim(),
                LendingDeskProfileService.normalizeTags(request.tags()),
                owner
        );

        return toResponse(itemRepository.save(item));
    }

    public List<EquipmentItemResponse> findAll() {
        return itemRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public EquipmentItemResponse findById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = findOrThrow(id);
        LendingDeskProfile owner = findOwnerOrThrow(request.ownerId());

        item.setAssetName(request.assetName().trim());
        item.setDescription(request.description().trim());
        item.setTags(LendingDeskProfileService.normalizeTags(request.tags()));
        item.setOwner(owner);

        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = findOrThrow(id);

        if (request.assetName() != null) {
            item.setAssetName(LendingDeskProfileService.requireNonBlank(request.assetName(), "assetName"));
        }
        if (request.description() != null) {
            item.setDescription(LendingDeskProfileService.requireNonBlank(request.description(), "description"));
        }
        if (request.tags() != null) {
            if (request.tags().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tags must contain at least one tag");
            }
            item.setTags(LendingDeskProfileService.normalizeTags(request.tags()));
        }
        if (request.ownerId() != null) {
            item.setOwner(findOwnerOrThrow(request.ownerId()));
        }

        return toResponse(itemRepository.save(item));
    }

    public List<EquipmentItemResponse> searchByTag(String tag) {
        String normalizedTag = LendingDeskProfileService.requireNonBlank(tag, "tag");
        return itemRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lending desk profile not found with id: " + ownerId
            );
        }
        return itemRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private EquipmentItem findOrThrow(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found with id: " + id
                ));
    }

    private LendingDeskProfile findOwnerOrThrow(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + ownerId
                ));
    }

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        return new EquipmentItemResponse(
                item.getId(),
                item.getAssetName(),
                item.getDescription(),
                Set.copyOf(item.getTags()),
                item.getOwner().getId()
        );
    }
}
