package com.example.resourcebooking.dto.reservation;

import com.example.resourcebooking.entity.ReservationStatus;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReservationUpdateRequest {

    private Long resourceId;

    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    private ReservationStatus status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    public ReservationUpdateRequest() {
    }

    public ReservationUpdateRequest(Long resourceId, BigDecimal price, ReservationStatus status, LocalDateTime startTime, LocalDateTime endTime) {
        this.resourceId = resourceId;
        this.price = price;
        this.status = status;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
