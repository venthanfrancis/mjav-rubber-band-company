package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class InvoiceResponseDto {

    private Long id;
    private Long customerId;
    private Long orderId;
    private String invoiceNumber;
    private BigDecimal totalAmount;
    private String currency;
    private InvoiceStatus status;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private String notes;
    private List<InvoiceLineItemResponseDto> lineItems;
    private LocalDateTime createdAt;

    public InvoiceResponseDto(
            Long id,
            Long customerId,
            Long orderId,
            String invoiceNumber,
            BigDecimal totalAmount,
            String currency,
            InvoiceStatus status,
            LocalDate invoiceDate,
            LocalDate dueDate,
            String notes,
            List<InvoiceLineItemResponseDto> lineItems,
            LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.orderId = orderId;
        this.invoiceNumber = invoiceNumber;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.status = status;
        this.invoiceDate = invoiceDate;
        this.dueDate = dueDate;
        this.notes = notes;
        this.lineItems = lineItems;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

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

    public List<InvoiceLineItemResponseDto> getLineItems() {
        return lineItems;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
