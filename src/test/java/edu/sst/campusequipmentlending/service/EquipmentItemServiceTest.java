package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipmentItemServiceTest {

    @Mock
    private EquipmentItemRepository itemRepository;

    @Mock
    private LendingDeskProfileRepository profileRepository;

    @InjectMocks
    private EquipmentItemService itemService;

    @Test
    void createRejectsUnknownOwnerWith404() {
        when(profileRepository.findById(99L)).thenReturn(Optional.empty());

        EquipmentItemCreateRequest request = new EquipmentItemCreateRequest(
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                Set.of("camera"),
                99L
        );

        assertThatThrownBy(() -> itemService.create(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void findByOwnerIdChecksOwnerExistsBeforeQueryingItems() {
        when(profileRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> itemService.findByOwnerId(99L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));

        verify(itemRepository, never()).findByOwner_Id(99L);
    }

    @Test
    void findByOwnerIdReturnsItemsWhenOwnerExists() {
        LendingDeskProfile owner = new LendingDeskProfile(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        ReflectionTestUtils.setField(owner, "id", 1L);

        EquipmentItem item = new EquipmentItem(
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                Set.of("camera"),
                owner
        );
        ReflectionTestUtils.setField(item, "id", 10L);

        when(profileRepository.existsById(1L)).thenReturn(true);
        when(itemRepository.findByOwner_Id(1L)).thenReturn(List.of(item));

        List<EquipmentItemResponse> results = itemService.findByOwnerId(1L);
        assertThat(results).hasSize(1);
        assertThat(results.getFirst().id()).isEqualTo(10L);
        assertThat(results.getFirst().ownerId()).isEqualTo(1L);
    }

    @Test
    void patchPreservesExistingFieldsWhenNull() {
        LendingDeskProfile owner = new LendingDeskProfile(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        ReflectionTestUtils.setField(owner, "id", 1L);

        EquipmentItem item = new EquipmentItem(
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                Set.of("camera"),
                owner
        );
        ReflectionTestUtils.setField(item, "id", 10L);

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(itemRepository.save(any(EquipmentItem.class))).thenAnswer(inv -> inv.getArgument(0));

        EquipmentItemResponse response = itemService.patch(
                10L,
                new EquipmentItemPatchRequest("Camera CAM-014-B", null, null, null)
        );

        assertThat(response.assetName()).isEqualTo("Camera CAM-014-B");
        assertThat(response.description()).isEqualTo("Mirrorless camera kit with battery and bag");
        assertThat(response.tags()).containsExactly("camera");
        assertThat(response.ownerId()).isEqualTo(1L);
    }
}
