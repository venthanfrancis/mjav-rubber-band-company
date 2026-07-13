package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OutstandingInvoiceReportDto {

    private Long invoiceId;
    private Long customerId;
    private String invoiceNumber;
    private BigDecimal totalAmount;
    private String currency;
    private InvoiceStatus status;
    private LocalDate dueDate;

    public OutstandingInvoiceReportDto(
            Long invoiceId,
            Long customerId,
            String invoiceNumber,
            BigDecimal totalAmount,
            String currency,
            InvoiceStatus status,
            LocalDate dueDate) {
        this.invoiceId = invoiceId;
        this.customerId = customerId;
        this.invoiceNumber = invoiceNumber;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.status = status;
        this.dueDate = dueDate;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public Long getCustomerId() {
        return customerId;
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

    public LocalDate getDueDate() {
        return dueDate;
    }
}
