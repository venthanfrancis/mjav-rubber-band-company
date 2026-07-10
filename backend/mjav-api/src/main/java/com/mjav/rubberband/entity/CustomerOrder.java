package com.mjav.rubberband.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    private Long quotationId;

    @Column(nullable = false)
    private String orderNumber;

    @Column(nullable = false, length = 2000)
    private String productsOrdered;

    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String currency = "CAD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CONFIRMED;

    @Column(length = 2000)
    private String deliveryNotes;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public CustomerOrder() {
    }

    public CustomerOrder(
            Long customerId,
            Long quotationId,
            String orderNumber,
            String productsOrdered,
            BigDecimal totalAmount,
            String currency,
            OrderStatus status,
            String deliveryNotes) {
        this.customerId = customerId;
        this.quotationId = quotationId;
        this.orderNumber = orderNumber;
        this.productsOrdered = productsOrdered;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.status = status;
        this.deliveryNotes = deliveryNotes;
    }

    public Long getId() {
        return id;
    }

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

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
