package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LendingDeskProfileServiceTest {

    @Mock
    private LendingDeskProfileRepository profileRepository;

    @InjectMocks
    private LendingDeskProfileService profileService;

    @Test
    void createRejectsDuplicateEmailWith409() {
        LendingDeskProfile existing = new LendingDeskProfile(
                "Existing Desk",
                "media-desk@example.test",
                "Summary",
                Set.of("media")
        );
        ReflectionTestUtils.setField(existing, "id", 1L);

        when(profileRepository.findByEmailIgnoreCase("media-desk@example.test"))
                .thenReturn(Optional.of(existing));

        LendingDeskProfileCreateRequest request = new LendingDeskProfileCreateRequest(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );

        assertThatThrownBy(() -> profileService.create(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void patchPreservesUnchangedAndNullFields() {
        LendingDeskProfile existing = new LendingDeskProfile(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        ReflectionTestUtils.setField(existing, "id", 1L);

        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepository.save(any(LendingDeskProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        LendingDeskProfilePatchRequest patchRequest = new LendingDeskProfilePatchRequest(
                null,
                null,
                "Updated camera and audio equipment",
                null
        );

        LendingDeskProfileResponse response = profileService.patch(1L, patchRequest);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.deskName()).isEqualTo("Media Lab Lending Desk");
        assertThat(response.email()).isEqualTo("media-desk@example.test");
        assertThat(response.equipmentSummary()).isEqualTo("Updated camera and audio equipment");
        assertThat(response.tags()).containsExactly("media");
    }

    @Test
    void searchByTagRejectsBlankInputWith400() {
        assertThatThrownBy(() -> profileService.searchByTag("   "))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
    }
}
