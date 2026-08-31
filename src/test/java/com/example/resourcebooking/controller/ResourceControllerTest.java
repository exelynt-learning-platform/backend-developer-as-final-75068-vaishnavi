package com.example.resourcebooking.controller;

import com.example.resourcebooking.dto.resource.ResourceRequest;
import com.example.resourcebooking.dto.resource.ResourceResponse;
import com.example.resourcebooking.service.ResourceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ResourceService resourceService;

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getAllResources_UserRole_Returns200() throws Exception {
        ResourceResponse res = new ResourceResponse(1L, "Room A", "Desc", "ROOM", true, LocalDateTime.now(), LocalDateTime.now());
        when(resourceService.getAllResources()).thenReturn(List.of(res));

        mockMvc.perform(get("/resources"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Room A"));
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void createResource_UserRole_Returns403Forbidden() throws Exception {
        ResourceRequest request = new ResourceRequest("New Room", "Desc", "ROOM", true);

        mockMvc.perform(post("/resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void createResource_AdminRole_Returns201Created() throws Exception {
        ResourceRequest request = new ResourceRequest("New Room", "Desc", "ROOM", true);
        ResourceResponse response = new ResourceResponse(1L, "New Room", "Desc", "ROOM", true, LocalDateTime.now(), LocalDateTime.now());

        when(resourceService.createResource(any(ResourceRequest.class))).thenReturn(response);

        mockMvc.perform(post("/resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Room"));
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void deleteResource_UserRole_Returns403Forbidden() throws Exception {
        mockMvc.perform(delete("/resources/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void deleteResource_AdminRole_Returns204NoContent() throws Exception {
        doNothing().when(resourceService).deleteResource(1L);

        mockMvc.perform(delete("/resources/1"))
                .andExpect(status().isNoContent());
    }
}
