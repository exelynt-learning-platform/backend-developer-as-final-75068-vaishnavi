package com.example.resourcebooking.security;

import com.example.resourcebooking.dto.reservation.ReservationResponse;
import com.example.resourcebooking.entity.ReservationStatus;
import com.example.resourcebooking.exception.UnauthorizedAccessException;
import com.example.resourcebooking.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OwnershipSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @Test
    void unauthenticatedRequest_Returns401Unauthorized() throws Exception {
        mockMvc.perform(get("/reservations/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "usera", roles = {"USER"})
    void userAccessingOwnReservation_Returns200OK() throws Exception {
        ReservationResponse res = new ReservationResponse(100L, 1L, "usera", 1L, "Room A", new BigDecimal("300.00"), ReservationStatus.CONFIRMED, LocalDateTime.now(), LocalDateTime.now(), LocalDateTime.now(), LocalDateTime.now());
        when(reservationService.getReservationById(eq(100L), eq("usera"))).thenReturn(res);

        mockMvc.perform(get("/reservations/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100L))
                .andExpect(jsonPath("$.username").value("usera"));
    }

    @Test
    @WithMockUser(username = "userb", roles = {"USER"})
    void userAccessingOtherUserReservation_Returns403Forbidden() throws Exception {
        when(reservationService.getReservationById(eq(100L), eq("userb")))
                .thenThrow(new UnauthorizedAccessException("Access denied: You do not own this reservation"));

        mockMvc.perform(get("/reservations/100"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access denied: You do not own this reservation"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminAccessingAnyReservation_Returns200OK() throws Exception {
        ReservationResponse res = new ReservationResponse(100L, 1L, "usera", 1L, "Room A", new BigDecimal("300.00"), ReservationStatus.CONFIRMED, LocalDateTime.now(), LocalDateTime.now(), LocalDateTime.now(), LocalDateTime.now());
        when(reservationService.getReservationById(eq(100L), eq("admin"))).thenReturn(res);

        mockMvc.perform(get("/reservations/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100L));
    }
}
