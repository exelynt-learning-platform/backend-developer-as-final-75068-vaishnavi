package com.example.resourcebooking.service;

import com.example.resourcebooking.dto.reservation.ReservationRequest;
import com.example.resourcebooking.dto.reservation.ReservationResponse;
import com.example.resourcebooking.dto.reservation.ReservationUpdateRequest;
import com.example.resourcebooking.entity.Reservation;
import com.example.resourcebooking.entity.ReservationStatus;
import com.example.resourcebooking.entity.Resource;
import com.example.resourcebooking.entity.Role;
import com.example.resourcebooking.entity.User;
import com.example.resourcebooking.exception.BadRequestException;
import com.example.resourcebooking.exception.ReservationNotFoundException;
import com.example.resourcebooking.exception.ResourceNotFoundException;
import com.example.resourcebooking.exception.UnauthorizedAccessException;
import com.example.resourcebooking.repository.ReservationRepository;
import com.example.resourcebooking.repository.ResourceRepository;
import com.example.resourcebooking.repository.UserRepository;
import com.example.resourcebooking.repository.specification.ReservationSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              ResourceRepository resourceRepository,
                              UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, String username) {
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found: " + username));

        // Validate date/time range
        validateDateTimeRange(request.getStartTime(), request.getEndTime());

        // Validate price
        validatePrice(request.getPrice());

        // Validate resource
        Resource resource = resourceRepository.findById(request.getResourceId())
                .orElseThrow(() -> new ResourceNotFoundException(request.getResourceId()));

        if (Boolean.FALSE.equals(resource.getAvailable())) {
            throw new BadRequestException("Resource '" + resource.getName() + "' is currently not available for booking");
        }

        // Validate overlapping reservations for the same resource
        checkOverlappingReservations(resource.getId(), request.getStartTime(), request.getEndTime(), null);

        Reservation reservation = new Reservation(
                currentUser,
                resource,
                request.getPrice(),
                request.getStatus(),
                request.getStartTime(),
                request.getEndTime()
        );

        Reservation savedReservation = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(savedReservation);
    }

    @Transactional(readOnly = true)
    public Page<ReservationResponse> getReservations(String username, ReservationStatus status, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found: " + username));

        // Scope user filter: ADMIN sees all matching filters; USER sees ONLY their own reservations
        User userFilter = (currentUser.getRole() == Role.ADMIN) ? null : currentUser;

        Specification<Reservation> spec = ReservationSpecification.filter(userFilter, status, minPrice, maxPrice);

        return reservationRepository.findAll(spec, pageable)
                .map(ReservationResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id, String username) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found: " + username));

        // Enforce ownership: USER can only access their own reservation; ADMIN can access any
        validateOwnershipOrAdmin(reservation, currentUser);

        return ReservationResponse.fromEntity(reservation);
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, ReservationUpdateRequest request, String username) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found: " + username));

        // Enforce ownership
        validateOwnershipOrAdmin(reservation, currentUser);

        if (request.getResourceId() != null && !request.getResourceId().equals(reservation.getResource().getId())) {
            Resource newResource = resourceRepository.findById(request.getResourceId())
                    .orElseThrow(() -> new ResourceNotFoundException(request.getResourceId()));
            if (Boolean.FALSE.equals(newResource.getAvailable())) {
                throw new BadRequestException("Resource '" + newResource.getName() + "' is currently not available");
            }
            reservation.setResource(newResource);
        }

        LocalDateTime newStartTime = request.getStartTime() != null ? request.getStartTime() : reservation.getStartTime();
        LocalDateTime newEndTime = request.getEndTime() != null ? request.getEndTime() : reservation.getEndTime();

        validateDateTimeRange(newStartTime, newEndTime);
        reservation.setStartTime(newStartTime);
        reservation.setEndTime(newEndTime);

        if (request.getPrice() != null) {
            validatePrice(request.getPrice());
            reservation.setPrice(request.getPrice());
        }

        if (request.getStatus() != null) {
            reservation.setStatus(request.getStatus());
        }

        // Re-check overlap if times or resource changed
        checkOverlappingReservations(reservation.getResource().getId(), newStartTime, newEndTime, reservation.getId());

        Reservation updated = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(updated);
    }

    @Transactional
    public void deleteReservation(Long id, String username) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found: " + username));

        // Enforce ownership
        validateOwnershipOrAdmin(reservation, currentUser);

        reservationRepository.delete(reservation);
    }

    private void validateOwnershipOrAdmin(Reservation reservation, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN && !reservation.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("Access denied: You do not own this reservation");
        }
    }

    private void validateDateTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new BadRequestException("Both startTime and endTime are required");
        }
        if (!startTime.isBefore(endTime)) {
            throw new BadRequestException("startTime must be strictly before endTime");
        }
    }

    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Price must be greater than 0");
        }
    }

    private void checkOverlappingReservations(Long resourceId, LocalDateTime startTime, LocalDateTime endTime, Long excludeReservationId) {
        boolean exists = reservationRepository.hasOverlappingReservations(
                resourceId,
                List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED),
                startTime,
                endTime,
                excludeReservationId
        );
        if (exists) {
            throw new BadRequestException("Resource is already reserved for the selected time range");
        }
    }
}
