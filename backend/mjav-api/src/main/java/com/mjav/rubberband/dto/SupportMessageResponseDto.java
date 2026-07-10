package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.SupportMessageStatus;

import java.time.LocalDateTime;

public class SupportMessageResponseDto {

    private Long id;
    private Long customerId;
    private String subject;
    private String message;
    private SupportMessageStatus status;
    private LocalDateTime createdAt;

    public SupportMessageResponseDto(
            Long id,
            Long customerId,
            String subject,
            String message,
            SupportMessageStatus status,
            LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.subject = subject;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }

    public SupportMessageStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
