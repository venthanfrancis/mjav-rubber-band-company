package com.mjav.rubberband.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public class CreateEnquiryRequestDto {

    @NotBlank(message = "Full name is required")
    @Size(max = 120, message = "Full name must be 120 characters or less")
    private String fullName;

    @NotBlank(message = "Company name is required")
    @Size(max = 160, message = "Company name must be 160 characters or less")
    private String companyName;

    @NotBlank(message = "Email address is required")
    @Email(message = "Email address must be valid")
    @Size(max = 160, message = "Email address must be 160 characters or less")
    private String emailAddress;

    @NotBlank(message = "Phone number is required")
    @Size(max = 40, message = "Phone number must be 40 characters or less")
    private String phoneNumber;

    @NotBlank(message = "Company type is required")
    @Size(max = 80, message = "Company type must be 80 characters or less")
    private String companyType;

    @NotBlank(message = "Products required is required")
    @Size(max = 1000, message = "Products required must be 1000 characters or less")
    private String productsRequired;

    @Size(max = 2000, message = "Message must be 2000 characters or less")
    private String message;

    @Valid
    @Size(max = 20, message = "Product items must be 20 or less")
    private List<CreateEnquiryProductItemDto> productItems;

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

    public List<CreateEnquiryProductItemDto> getProductItems() {
        return productItems;
    }
}
