package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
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

@WebMvcTest(EquipmentItemController.class)
class EquipmentItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EquipmentItemService itemService;

    @Test
    void createReturns201WithResponseDto() throws Exception {
        EquipmentItemResponse response = new EquipmentItemResponse(
                10L,
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                Set.of("camera"),
                1L
        );
        when(itemService.create(any(EquipmentItemCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetName": "Camera CAM-014",
                                  "description": "Mirrorless camera kit with battery and bag",
                                  "tags": ["camera"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014"))
                .andExpect(jsonPath("$.ownerId").value(1));
    }

    @Test
    void createReturns404WhenOwnerMissing() throws Exception {
        when(itemService.create(any(EquipmentItemCreateRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetName": "Camera CAM-014",
                                  "description": "Mirrorless camera kit with battery and bag",
                                  "tags": ["camera"],
                                  "ownerId": 999
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceReturns200() throws Exception {
        EquipmentItemResponse response = new EquipmentItemResponse(
                10L,
                "Camera CAM-014 Pro",
                "Updated kit",
                Set.of("camera", "video"),
                1L
        );
        when(itemService.replace(eq(10L), any(EquipmentItemReplaceRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetName": "Camera CAM-014 Pro",
                                  "description": "Updated kit",
                                  "tags": ["camera", "video"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014 Pro"));
    }

    @Test
    void patchReturns200() throws Exception {
        EquipmentItemResponse response = new EquipmentItemResponse(
                10L,
                "Camera CAM-014",
                "Updated description only",
                Set.of("camera"),
                1L
        );
        when(itemService.patch(eq(10L), any(EquipmentItemPatchRequest.class))).thenReturn(response);

        mockMvc.perform(patch("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Updated description only"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated description only"));
    }

    @Test
    void searchByTagReturnsEmptyArrayWhenNoMatches() throws Exception {
        when(itemService.searchByTag("nonexistent")).thenReturn(List.of());

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void findByOwnerIdReturns200() throws Exception {
        EquipmentItemResponse response = new EquipmentItemResponse(
                10L,
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                Set.of("camera"),
                1L
        );
        when(itemService.findByOwnerId(1L)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ownerId").value(1));
    }

    @Test
    void findByOwnerIdReturns404WhenOwnerMissing() throws Exception {
        when(itemService.findByOwnerId(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));

        mockMvc.perform(get("/api/listings/by-owner/999"))
                .andExpect(status().isNotFound());
    }
}
