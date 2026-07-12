package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.InvoiceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CreateInvoiceRequestDto {

    @NotNull(message = "Customer id is required")
    @Positive(message = "Customer id must be greater than 0")
    private Long customerId;

    @NotNull(message = "Order id is required")
    @Positive(message = "Order id must be greater than 0")
    private Long orderId;

    @NotBlank(message = "Invoice number is required")
    @Size(max = 80, message = "Invoice number must be 80 characters or less")
    private String invoiceNumber;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.01", message = "Total amount must be greater than 0")
    private BigDecimal totalAmount;

    @NotBlank(message = "Currency is required")
    @Size(max = 10, message = "Currency must be 10 characters or less")
    private String currency;

    @NotNull(message = "Status is required")
    private InvoiceStatus status;

    @NotNull(message = "Invoice date is required")
    private LocalDate invoiceDate;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    @Size(max = 2000, message = "Notes must be 2000 characters or less")
    private String notes;

    @Valid
    @Size(max = 30, message = "Line items must be 30 or less")
    private List<CreateInvoiceLineItemDto> lineItems;

    public Long getCustomerId() {
        return customerId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getNotes() {
        return notes;
    }

    public List<CreateInvoiceLineItemDto> getLineItems() {
        return lineItems;
    }
}
