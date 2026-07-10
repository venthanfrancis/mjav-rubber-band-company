package com.mjav.rubberband.dto;

import java.time.LocalDateTime;

public class AdminCustomerResponseDto {

    private Long customerId;
    private Long userId;
    private String companyName;
    private String contactPerson;
    private String email;
    private String phone;
    private String companyType;
    private boolean active;
    private LocalDateTime createdAt;

    public AdminCustomerResponseDto(
            Long customerId,
            Long userId,
            String companyName,
            String contactPerson,
            String email,
            String phone,
            String companyType,
            boolean active,
            LocalDateTime createdAt) {
        this.customerId = customerId;
        this.userId = userId;
        this.companyName = companyName;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.companyType = companyType;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getCompanyType() {
        return companyType;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
