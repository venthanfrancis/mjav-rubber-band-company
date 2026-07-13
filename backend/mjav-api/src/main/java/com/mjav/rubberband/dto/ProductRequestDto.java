package com.mjav.rubberband.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProductRequestDto {

    @NotBlank(message = "Product name is required")
    @Size(max = 160, message = "Product name must be 160 characters or less")
    private String productName;

    @NotBlank(message = "Slug is required")
    @Size(max = 160, message = "Slug must be 160 characters or less")
    private String slug;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must be 1000 characters or less")
    private String description;

    @Size(max = 500, message = "Available colors must be 500 characters or less")
    private String availableColors;

    @Size(max = 500, message = "Available sizes must be 500 characters or less")
    private String availableSizes;

    @Size(max = 500, message = "Best for must be 500 characters or less")
    private String bestFor;

    @Size(max = 500, message = "Image URL must be 500 characters or less")
    private String imageUrl;

    private boolean active = true;

    public String getProductName() {
        return productName;
    }

    public String getSlug() {
        return slug;
    }

    public String getDescription() {
        return description;
    }

    public String getAvailableColors() {
        return availableColors;
    }

    public String getAvailableSizes() {
        return availableSizes;
    }

    public String getBestFor() {
        return bestFor;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isActive() {
        return active;
    }
}
