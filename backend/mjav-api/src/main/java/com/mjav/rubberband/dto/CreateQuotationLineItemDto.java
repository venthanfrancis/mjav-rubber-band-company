package com.mjav.rubberband.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CreateQuotationLineItemDto {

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

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", message = "Unit price must be 0 or greater")
    private BigDecimal unitPrice;

    @NotNull(message = "Line total is required")
    @DecimalMin(value = "0.00", message = "Line total must be 0 or greater")
    private BigDecimal lineTotal;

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
