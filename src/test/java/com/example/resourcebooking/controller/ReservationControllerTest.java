package com.example.resourcebooking.controller;

import com.example.resourcebooking.dto.reservation.ReservationRequest;
import com.example.resourcebooking.dto.reservation.ReservationResponse;
import com.example.resourcebooking.entity.ReservationStatus;
import com.example.resourcebooking.service.ReservationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReservationService reservationService;

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void createReservation_Success_NoUserIdInBody() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);
        ReservationRequest request = new ReservationRequest(1L, new BigDecimal("250.00"), ReservationStatus.PENDING, start, end);

        ReservationResponse response = new ReservationResponse(10L, 1L, "user", 1L, "Room A", new BigDecimal("250.00"), ReservationStatus.PENDING, start, end, LocalDateTime.now(), LocalDateTime.now());

        when(reservationService.createReservation(any(ReservationRequest.class), eq("user"))).thenReturn(response);

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.price").value(250.00));
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getReservations_WithPaginationAndFiltering_ReturnsPage() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);
        ReservationResponse response = new ReservationResponse(10L, 1L, "user", 1L, "Room A", new BigDecimal("250.00"), ReservationStatus.CONFIRMED, start, end, LocalDateTime.now(), LocalDateTime.now());

        PageImpl<ReservationResponse> page = new PageImpl<>(List.of(response));

        when(reservationService.getReservations(eq("user"), eq(ReservationStatus.CONFIRMED), any(), any(), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/reservations")
                        .param("status", "CONFIRMED")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10L))
                .andExpect(jsonPath("$.content[0].status").value("CONFIRMED"));
    }
}
