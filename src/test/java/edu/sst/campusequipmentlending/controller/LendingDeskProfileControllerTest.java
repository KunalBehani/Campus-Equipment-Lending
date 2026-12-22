package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LendingDeskProfileController.class)
class LendingDeskProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LendingDeskProfileService profileService;

    @Test
    void createReturns201WithResponseDto() throws Exception {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse(
                1L,
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        when(profileService.create(any(LendingDeskProfileCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Media Lab Lending Desk",
                                  "email": "media-desk@example.test",
                                  "equipmentSummary": "Camera and audio equipment",
                                  "tags": ["media"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$.email").value("media-desk@example.test"))
                .andExpect(jsonPath("$.tags[0]").value("media"));
    }

    @Test
    void createReturns400OnInvalidInput() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "",
                                  "email": "not-an-email",
                                  "equipmentSummary": "Camera and audio equipment",
                                  "tags": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturns409OnDuplicateEmail() throws Exception {
        when(profileService.create(any(LendingDeskProfileCreateRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists"));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Media Lab Lending Desk",
                                  "email": "media-desk@example.test",
                                  "equipmentSummary": "Camera and audio equipment",
                                  "tags": ["media"]
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void findAllReturnsEmptyArrayWhenNoProfilesExist() throws Exception {
        when(profileService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void findByIdReturns404WhenMissing() throws Exception {
        when(profileService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        mockMvc.perform(get("/api/profiles/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceReturns200() throws Exception {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse(
                1L,
                "Updated Media Desk",
                "updated@example.test",
                "Updated summary",
                Set.of("media", "audio")
        );
        when(profileService.replace(eq(1L), any(LendingDeskProfileReplaceRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Updated Media Desk",
                                  "email": "updated@example.test",
                                  "equipmentSummary": "Updated summary",
                                  "tags": ["media", "audio"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName").value("Updated Media Desk"));
    }

    @Test
    void patchReturns200() throws Exception {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse(
                1L,
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Updated equipment summary",
                Set.of("media")
        );
        when(profileService.patch(eq(1L), any(LendingDeskProfilePatchRequest.class))).thenReturn(response);

        mockMvc.perform(patch("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "equipmentSummary": "Updated equipment summary"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equipmentSummary").value("Updated equipment summary"));
    }

    @Test
    void searchByTagReturns200() throws Exception {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse(
                1L,
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        when(profileService.searchByTag("MeDiA")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/profiles/search").param("tag", "MeDiA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }
}
