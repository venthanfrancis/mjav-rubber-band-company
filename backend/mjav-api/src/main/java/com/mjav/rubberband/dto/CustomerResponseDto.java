package com.mjav.rubberband.dto;

import java.time.LocalDateTime;

public class CustomerResponseDto {

    private Long id;
    private Long userId;
    private String contactName;
    private String email;
    private String companyName;
    private String companyType;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String province;
    private String postalCode;
    private String country;
    private boolean active;
    private LocalDateTime createdAt;

    public CustomerResponseDto() {
    }

    public CustomerResponseDto(
            Long id,
            Long userId,
            String contactName,
            String email,
            String companyName,
            String companyType,
            String phone,
            String addressLine1,
            String addressLine2,
            String city,
            String province,
            String postalCode,
            String country,
            boolean active,
            LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.contactName = contactName;
        this.email = email;
        this.companyName = companyName;
        this.companyType = companyType;
        this.phone = phone;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.province = province;
        this.postalCode = postalCode;
        this.country = country;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getContactName() {
        return contactName;
    }

    public String getEmail() {
        return email;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCompanyType() {
        return companyType;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public String getCity() {
        return city;
    }

    public String getProvince() {
        return province;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
