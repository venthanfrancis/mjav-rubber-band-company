package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.QuotationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public class CreateQuotationRequestDto {

    @NotNull(message = "Customer id is required")
    @Positive(message = "Customer id must be greater than 0")
    private Long customerId;

    @Positive(message = "Enquiry id must be greater than 0")
    private Long enquiryId;

    @NotBlank(message = "Quotation number is required")
    @Size(max = 80, message = "Quotation number must be 80 characters or less")
    private String quotationNumber;

    @NotBlank(message = "Products quoted is required")
    @Size(max = 2000, message = "Products quoted must be 2000 characters or less")
    private String productsQuoted;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.01", message = "Total amount must be greater than 0")
    private BigDecimal totalAmount;

    @NotBlank(message = "Currency is required")
    @Size(max = 10, message = "Currency must be 10 characters or less")
    private String currency;

    @NotNull(message = "Status is required")
    private QuotationStatus status;

    @Size(max = 2000, message = "Notes must be 2000 characters or less")
    private String notes;

    @Valid
    @Size(max = 30, message = "Line items must be 30 or less")
    private List<CreateQuotationLineItemDto> lineItems;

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

    public List<CreateQuotationLineItemDto> getLineItems() {
        return lineItems;
    }
}
