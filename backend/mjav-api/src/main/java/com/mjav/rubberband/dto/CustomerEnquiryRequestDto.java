package com.mjav.rubberband.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CustomerEnquiryRequestDto {

    @NotBlank(message = "Products required is required")
    @Size(max = 1000, message = "Products required must be 1000 characters or less")
    private String productsRequired;

    @Size(max = 2000, message = "Message must be 2000 characters or less")
    private String message;

    @Valid
    @Size(max = 20, message = "Product items must be 20 or less")
    private List<CreateEnquiryProductItemDto> productItems;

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
