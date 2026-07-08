package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.EnquiryStatus;

import java.time.LocalDateTime;

public class EnquiryResponseDto {

    private Long id;
    private Long customerId;
    private String fullName;
    private String companyName;
    private String emailAddress;
    private String phoneNumber;
    private String companyType;
    private String productsRequired;
    private String message;
    private EnquiryStatus status;
    private LocalDateTime createdAt;

    public EnquiryResponseDto(
            Long id,
            Long customerId,
            String fullName,
            String companyName,
            String emailAddress,
            String phoneNumber,
            String companyType,
            String productsRequired,
            String message,
            EnquiryStatus status,
            LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.fullName = fullName;
        this.companyName = companyName;
        this.emailAddress = emailAddress;
        this.phoneNumber = phoneNumber;
        this.companyType = companyType;
        this.productsRequired = productsRequired;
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

    public String getFullName() {
        return fullName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getCompanyType() {
        return companyType;
    }

    public String getProductsRequired() {
        return productsRequired;
    }

    public String getMessage() {
        return message;
    }

    public EnquiryStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}