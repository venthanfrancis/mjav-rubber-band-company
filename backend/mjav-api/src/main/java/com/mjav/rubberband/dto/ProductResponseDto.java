package com.mjav.rubberband.dto;

public class ProductResponseDto {

    private Long id;
    private String productName;
    private String slug;
    private String description;
    private String availableColors;
    private String availableSizes;
    private String bestFor;
    private String imageUrl;
    private boolean active;

    public ProductResponseDto(
            Long id,
            String productName,
            String slug,
            String description,
            String availableColors,
            String availableSizes,
            String bestFor,
            String imageUrl,
            boolean active) {
        this.id = id;
        this.productName = productName;
        this.slug = slug;
        this.description = description;
        this.availableColors = availableColors;
        this.availableSizes = availableSizes;
        this.bestFor = bestFor;
        this.imageUrl = imageUrl;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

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