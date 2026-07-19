package com.mjav.rubberband.dto;

import com.mjav.rubberband.enums.UserAccountStatus;

import java.time.LocalDateTime;

public class PendingAccountResponseDto {

    private final Long userId;
    private final Long customerId;
    private final String companyName;
    private final String fullName;
    private final String email;
    private final String phoneNumber;
    private final UserAccountStatus accountStatus;
    private final LocalDateTime createdAt;

    public PendingAccountResponseDto(
            Long userId,
            Long customerId,
            String companyName,
            String fullName,
            String email,
            String phoneNumber,
            UserAccountStatus accountStatus,
            LocalDateTime createdAt) {
        this.userId = userId;
        this.customerId = customerId;
        this.companyName = companyName;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public UserAccountStatus getAccountStatus() {
        return accountStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
