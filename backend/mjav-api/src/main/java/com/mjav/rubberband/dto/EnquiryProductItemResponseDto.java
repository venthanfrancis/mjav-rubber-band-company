package com.mjav.rubberband.dto;

public class EnquiryProductItemResponseDto {

    private Long id;
    private String productName;
    private String color;
    private String size;
    private String quantity;

    public EnquiryProductItemResponseDto(
            Long id,
            String productName,
            String color,
            String size,
            String quantity) {
        this.id = id;
        this.productName = productName;
        this.color = color;
        this.size = size;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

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
