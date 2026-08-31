package com.example.resourcebooking.controller;

import com.example.resourcebooking.dto.reservation.ReservationRequest;
import com.example.resourcebooking.dto.reservation.ReservationResponse;
import com.example.resourcebooking.dto.reservation.ReservationUpdateRequest;
import com.example.resourcebooking.entity.ReservationStatus;
import com.example.resourcebooking.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/reservations")
@Tag(name = "Reservations", description = "Reservation CRUD, filtering, pagination, and ownership management endpoints")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "Create a reservation (Authenticated USER / ADMIN)")
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication) {
        ReservationResponse created = reservationService.createReservation(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Get list of reservations with filtering, pagination, and sorting")
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<ReservationResponse>> getReservations(
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort,
            Authentication authentication) {

        Pageable pageable = PageRequest.of(page, size, parseSortOrders(sort));
        Page<ReservationResponse> reservations = reservationService.getReservations(
                authentication.getName(), status, minPrice, maxPrice, pageable);
        return ResponseEntity.ok(reservations);
    }

    @Operation(summary = "Get reservation by ID (Ownership enforced for USER)")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ReservationResponse> getReservationById(
            @PathVariable Long id,
            Authentication authentication) {
        ReservationResponse reservation = reservationService.getReservationById(id, authentication.getName());
        return ResponseEntity.ok(reservation);
    }

    @Operation(summary = "Update reservation (Ownership enforced for USER)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody ReservationUpdateRequest request,
            Authentication authentication) {
        ReservationResponse updated = reservationService.updateReservation(id, request, authentication.getName());
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete reservation (Ownership enforced for USER)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> deleteReservation(
            @PathVariable Long id,
            Authentication authentication) {
        reservationService.deleteReservation(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    private Sort parseSortOrders(String[] sort) {
        List<Sort.Order> orders = new ArrayList<>();
        if (sort != null && sort.length > 0) {
            if (sort[0].contains(",")) {
                for (String sortParam : sort) {
                    String[] parts = sortParam.split(",");
                    String property = parts[0].trim();
                    Sort.Direction direction = (parts.length > 1 && parts[1].equalsIgnoreCase("desc"))
                            ? Sort.Direction.DESC : Sort.Direction.ASC;
                    orders.add(new Sort.Order(direction, property));
                }
            } else {
                String property = sort[0].trim();
                Sort.Direction direction = (sort.length > 1 && sort[1].equalsIgnoreCase("desc"))
                        ? Sort.Direction.DESC : Sort.Direction.ASC;
                orders.add(new Sort.Order(direction, property));
            }
        }
        return orders.isEmpty() ? Sort.by("id").ascending() : Sort.by(orders);
    }
}
