package com.mjav.rubberband.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateEnquiryProductItemDto {

    @NotBlank(message = "Product name is required")
    @Size(max = 120, message = "Product name must be 120 characters or less")
    private String productName;

    @NotBlank(message = "Color is required")
    @Size(max = 80, message = "Color must be 80 characters or less")
    private String color;

    @NotBlank(message = "Size is required")
    @Size(max = 80, message = "Size must be 80 characters or less")
    private String size;

    @NotBlank(message = "Quantity is required")
    @Size(max = 80, message = "Quantity must be 80 characters or less")
    private String quantity;

    public String getProductName() {
        return productName;
    }

    public String getColor() {
        return color;
    }

    public String getSize() {
        return size;
    }

    public String getQuantity() {
        return quantity;
    }
}
