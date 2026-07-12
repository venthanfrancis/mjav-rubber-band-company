package com.mjav.rubberband.dto;

import java.math.BigDecimal;

public class QuotationLineItemResponseDto {

    private Long id;
    private String productName;
    private String color;
    private String size;
    private String quantity;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;

    public QuotationLineItemResponseDto(
            Long id,
            String productName,
            String color,
            String size,
            String quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {
        this.id = id;
        this.productName = productName;
        this.color = color;
        this.size = size;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}
