package com.mjav.rubberband.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "enquiries")
public class Enquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String emailAddress;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String companyType;

    @Column(nullable = false, length = 2000)
    private String productsRequired;

    @Column(length = 2000)
    private String message;

    @OneToMany(mappedBy = "enquiry", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<EnquiryProductItem> productItems = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnquiryStatus status = EnquiryStatus.NEW;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Enquiry() {
    }

    public Enquiry(
            String fullName,
            String companyName,
            String emailAddress,
            String phoneNumber,
            String companyType,
            String productsRequired,
            String message) {
        this.fullName = fullName;
        this.companyName = companyName;
        this.emailAddress = emailAddress;
        this.phoneNumber = phoneNumber;
        this.companyType = companyType;
        this.productsRequired = productsRequired;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getCompanyType() {
        return companyType;
    }

    public String getProductsRequired() {
        return productsRequired;
    }

    public String getMessage() {
        return message;
    }

    public List<EnquiryProductItem> getProductItems() {
        return Collections.unmodifiableList(productItems);
    }

    public void addProductItem(EnquiryProductItem productItem) {
        productItem.setEnquiry(this);
        productItems.add(productItem);
    }

    public EnquiryStatus getStatus() {
        return status;
    }

    public void setStatus(EnquiryStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
