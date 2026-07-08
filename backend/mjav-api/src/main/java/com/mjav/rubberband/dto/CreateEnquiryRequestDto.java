package com.mjav.rubberband.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CreateEnquiryRequestDto {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Email address is required")
    @Email(message = "Email address must be valid")
    private String emailAddress;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    @NotBlank(message = "Company type is required")
    private String companyType;

    @NotBlank(message = "Products required is required")
    private String productsRequired;

    private String message;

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
}