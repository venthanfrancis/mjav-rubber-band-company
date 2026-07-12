package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public class CreateOrderRequestDto {

    @NotNull(message = "Customer id is required")
    @Positive(message = "Customer id must be greater than 0")
    private Long customerId;

    @NotNull(message = "Quotation id is required")
    @Positive(message = "Quotation id must be greater than 0")
    private Long quotationId;

    @NotBlank(message = "Order number is required")
    @Size(max = 80, message = "Order number must be 80 characters or less")
    private String orderNumber;

    @NotBlank(message = "Products ordered is required")
    @Size(max = 2000, message = "Products ordered must be 2000 characters or less")
    private String productsOrdered;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.01", message = "Total amount must be greater than 0")
    private BigDecimal totalAmount;

    @NotBlank(message = "Currency is required")
    @Size(max = 10, message = "Currency must be 10 characters or less")
    private String currency;

    @NotNull(message = "Status is required")
    private OrderStatus status;

    @Size(max = 2000, message = "Delivery notes must be 2000 characters or less")
    private String deliveryNotes;

    @Valid
    @Size(max = 30, message = "Line items must be 30 or less")
    private List<CreateOrderLineItemDto> lineItems;

    public Long getCustomerId() {
        return customerId;
    }

    public Long getQuotationId() {
        return quotationId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getProductsOrdered() {
        return productsOrdered;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public List<CreateOrderLineItemDto> getLineItems() {
        return lineItems;
    }
}
