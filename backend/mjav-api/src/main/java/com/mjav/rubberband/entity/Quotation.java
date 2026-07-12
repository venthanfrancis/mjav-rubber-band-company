package com.mjav.rubberband.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "quotations")
public class Quotation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    private Long enquiryId;

    @Column(nullable = false)
    private String quotationNumber;

    @Column(nullable = false, length = 2000)
    private String productsQuoted;

    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String currency = "CAD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuotationStatus status = QuotationStatus.SENT;

    @Column(length = 2000)
    private String notes;

    @OneToMany(mappedBy = "quotation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuotationLineItem> lineItems = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Quotation() {
    }

    public Quotation(
            Long customerId,
            Long enquiryId,
            String quotationNumber,
            String productsQuoted,
            BigDecimal totalAmount,
            String currency,
            QuotationStatus status,
            String notes) {
        this.customerId = customerId;
        this.enquiryId = enquiryId;
        this.quotationNumber = quotationNumber;
        this.productsQuoted = productsQuoted;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.status = status;
        this.notes = notes;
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

    public void setStatus(QuotationStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public List<QuotationLineItem> getLineItems() {
        return Collections.unmodifiableList(lineItems);
    }

    public void addLineItem(QuotationLineItem lineItem) {
        lineItem.setQuotation(this);
        lineItems.add(lineItem);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
