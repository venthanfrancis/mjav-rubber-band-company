package com.mjav.rubberband.dto;

import com.mjav.rubberband.enums.UserAccountStatus;
import com.mjav.rubberband.enums.UserRole;

import java.time.LocalDateTime;

public class AdminUserResponseDto {

    private Long userId;
    private String fullName;
    private String email;
    private UserRole role;
    private boolean active;
    private UserAccountStatus accountStatus;
    private LocalDateTime createdAt;

    public AdminUserResponseDto(
            Long userId,
            String fullName,
            String email,
            UserRole role,
            boolean active,
            UserAccountStatus accountStatus,
            LocalDateTime createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.active = active;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public UserAccountStatus getAccountStatus() {
        return accountStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
