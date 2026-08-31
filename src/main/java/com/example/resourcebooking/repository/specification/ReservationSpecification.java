package com.example.resourcebooking.repository.specification;

import com.example.resourcebooking.entity.Reservation;
import com.example.resourcebooking.entity.ReservationStatus;
import com.example.resourcebooking.entity.User;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ReservationSpecification {

    public static Specification<Reservation> filter(User user, ReservationStatus status, BigDecimal minPrice, BigDecimal maxPrice) {
        Specification<Reservation> spec = Specification.where(null);

        if (user != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("user"), user));
        }

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        if (minPrice != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }

        if (maxPrice != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        return spec;
    }
}
