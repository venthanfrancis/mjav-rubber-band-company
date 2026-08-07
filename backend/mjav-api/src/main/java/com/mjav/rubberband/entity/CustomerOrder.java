package com.mjav.rubberband.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CONFIRMED;

    @Column(length = 2000)
    private String deliveryNotes;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<OrderLineItem> lineItems = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    @BatchSize(size = 50)
    private List<OrderStatusHistory> statusHistory = new ArrayList<>();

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

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getQuotationId() {
        return quotationId;
    }

    public void setQuotationId(Long quotationId) {
        this.quotationId = quotationId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getProductsOrdered() {
        return productsOrdered;
    }

    public void setProductsOrdered(String productsOrdered) {
        this.productsOrdered = productsOrdered;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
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

    public void setDeliveryNotes(String deliveryNotes) {
        this.deliveryNotes = deliveryNotes;
    }

    public List<OrderLineItem> getLineItems() {
        return Collections.unmodifiableList(lineItems);
    }

    public void addLineItem(OrderLineItem lineItem) {
        lineItem.setOrder(this);
        lineItems.add(lineItem);
    }

    public void replaceLineItems(List<OrderLineItem> replacementLineItems) {
        lineItems.clear();

        replacementLineItems.forEach(this::addLineItem);
    }

    public List<OrderStatusHistory> getStatusHistory() {
        return Collections.unmodifiableList(statusHistory);
    }

    public void recordStatus(OrderStatus status, String note) {
        OrderStatusHistory history = new OrderStatusHistory(status, note);
        history.setOrder(this);
        statusHistory.add(history);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
