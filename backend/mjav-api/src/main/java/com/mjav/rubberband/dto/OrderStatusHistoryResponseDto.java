package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.OrderStatus;

import java.time.LocalDateTime;

public class OrderStatusHistoryResponseDto {

    private Long id;
    private OrderStatus status;
    private String note;
    private LocalDateTime createdAt;

    public OrderStatusHistoryResponseDto(
            Long id,
            OrderStatus status,
            String note,
            LocalDateTime createdAt) {
        this.id = id;
        this.status = status;
        this.note = note;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
