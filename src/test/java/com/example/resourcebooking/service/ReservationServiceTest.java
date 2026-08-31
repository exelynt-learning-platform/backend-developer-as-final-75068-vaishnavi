package com.example.resourcebooking.service;

import com.example.resourcebooking.dto.reservation.ReservationRequest;
import com.example.resourcebooking.dto.reservation.ReservationResponse;
import com.example.resourcebooking.entity.Reservation;
import com.example.resourcebooking.entity.ReservationStatus;
import com.example.resourcebooking.entity.Resource;
import com.example.resourcebooking.entity.Role;
import com.example.resourcebooking.entity.User;
import com.example.resourcebooking.exception.BadRequestException;
import com.example.resourcebooking.exception.UnauthorizedAccessException;
import com.example.resourcebooking.repository.ReservationRepository;
import com.example.resourcebooking.repository.ResourceRepository;
import com.example.resourcebooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReservationService reservationService;

    private User userA;
    private User userB;
    private User adminUser;
    private Resource resource;
    private Reservation reservationA;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @BeforeEach
    void setUp() {
        userA = new User(1L, "usera@example.com", "pass", Role.USER);
        userB = new User(2L, "userb@example.com", "pass", Role.USER);
        adminUser = new User(3L, "admin@example.com", "pass", Role.ADMIN);

        resource = new Resource(10L, "Room A", "Meeting room", "ROOM", true);

        startTime = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        endTime = startTime.plusHours(2);

        reservationA = new Reservation(100L, userA, resource, new BigDecimal("500.00"), ReservationStatus.CONFIRMED, startTime, endTime);
    }

    @Test
    void createReservation_Success() {
        ReservationRequest request = new ReservationRequest(10L, new BigDecimal("500.00"), ReservationStatus.PENDING, startTime, endTime);

        when(userRepository.findByUsername("usera@example.com")).thenReturn(Optional.of(userA));
        when(resourceRepository.findById(10L)).thenReturn(Optional.of(resource));
        when(reservationRepository.hasOverlappingReservations(eq(10L), any(), eq(startTime), eq(endTime), eq(null)))
                .thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservationA);

        ReservationResponse response = reservationService.createReservation(request, "usera@example.com");

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(new BigDecimal("500.00"), response.getPrice());
    }

    @Test
    void createReservation_InvalidTimeRange_ThrowsException() {
        ReservationRequest request = new ReservationRequest(10L, new BigDecimal("500.00"), ReservationStatus.PENDING, endTime, startTime); // start > end

        when(userRepository.findByUsername("usera@example.com")).thenReturn(Optional.of(userA));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> reservationService.createReservation(request, "usera@example.com"));

        assertEquals("startTime must be strictly before endTime", ex.getMessage());
    }

    @Test
    void createReservation_InvalidPrice_ThrowsException() {
        ReservationRequest request = new ReservationRequest(10L, new BigDecimal("-10.00"), ReservationStatus.PENDING, startTime, endTime);

        when(userRepository.findByUsername("usera@example.com")).thenReturn(Optional.of(userA));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> reservationService.createReservation(request, "usera@example.com"));

        assertEquals("Price must be greater than 0", ex.getMessage());
    }

    @Test
    void getReservationById_UserAccessOwn_Success() {
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservationA));
        when(userRepository.findByUsername("usera@example.com")).thenReturn(Optional.of(userA));

        ReservationResponse response = reservationService.getReservationById(100L, "usera@example.com");

        assertNotNull(response);
        assertEquals(100L, response.getId());
    }

    @Test
    void getReservationById_UserAccessOtherUserReservation_ThrowsUnauthorizedAccessException() {
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservationA));
        when(userRepository.findByUsername("userb@example.com")).thenReturn(Optional.of(userB));

        assertThrows(UnauthorizedAccessException.class,
                () -> reservationService.getReservationById(100L, "userb@example.com"));
    }

    @Test
    void getReservationById_AdminAccessAnyReservation_Success() {
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservationA));
        when(userRepository.findByUsername("admin@example.com")).thenReturn(Optional.of(adminUser));

        ReservationResponse response = reservationService.getReservationById(100L, "admin@example.com");

        assertNotNull(response);
        assertEquals(100L, response.getId());
    }
}
