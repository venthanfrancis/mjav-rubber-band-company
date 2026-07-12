package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.QuotationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class QuotationResponseDto {

    private Long id;
    private Long customerId;
    private Long enquiryId;
    private String quotationNumber;
    private String productsQuoted;
    private BigDecimal totalAmount;
    private String currency;
    private QuotationStatus status;
    private String notes;
    private List<QuotationLineItemResponseDto> lineItems;
    private LocalDateTime createdAt;

    public QuotationResponseDto(
            Long id,
            Long customerId,
            Long enquiryId,
            String quotationNumber,
            String productsQuoted,
            BigDecimal totalAmount,
            String currency,
            QuotationStatus status,
            String notes,
            List<QuotationLineItemResponseDto> lineItems,
            LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.enquiryId = enquiryId;
        this.quotationNumber = quotationNumber;
        this.productsQuoted = productsQuoted;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.status = status;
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

    public Long getEnquiryId() {
        return enquiryId;
    }

    public String getQuotationNumber() {
        return quotationNumber;
    }

    public String getProductsQuoted() {
        return productsQuoted;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public QuotationStatus getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public List<QuotationLineItemResponseDto> getLineItems() {
        return lineItems;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
