package com.mjav.rubberband.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateCustomerRequestDto {

    @NotBlank(message = "Company name is required")
    @Size(max = 160, message = "Company name must be 160 characters or less")
    private String companyName;

    @NotBlank(message = "Company type is required")
    @Size(max = 80, message = "Company type must be 80 characters or less")
    private String companyType;

    @Size(max = 40, message = "Phone must be 40 characters or less")
    private String phone;

    @Size(max = 160, message = "Address line 1 must be 160 characters or less")
    private String addressLine1;

    @Size(max = 160, message = "Address line 2 must be 160 characters or less")
    private String addressLine2;

    @Size(max = 80, message = "City must be 80 characters or less")
    private String city;

    @Size(max = 80, message = "Province must be 80 characters or less")
    private String province;

    @Size(max = 20, message = "Postal code must be 20 characters or less")
    private String postalCode;

    @Size(max = 80, message = "Country must be 80 characters or less")
    private String country;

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
}
