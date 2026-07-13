package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponseDto {

    private Long id;
    private Long customerId;
    private Long quotationId;
    private String orderNumber;
    private String productsOrdered;
    private BigDecimal totalAmount;
    private String currency;
    private OrderStatus status;
    private String deliveryNotes;
    private List<OrderLineItemResponseDto> lineItems;
    private List<OrderStatusHistoryResponseDto> statusHistory;
    private LocalDateTime createdAt;

    public OrderResponseDto(
            Long id,
            Long customerId,
            Long quotationId,
            String orderNumber,
            String productsOrdered,
            BigDecimal totalAmount,
            String currency,
            OrderStatus status,
            String deliveryNotes,
            List<OrderLineItemResponseDto> lineItems,
            List<OrderStatusHistoryResponseDto> statusHistory,
            LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.quotationId = quotationId;
        this.orderNumber = orderNumber;
        this.productsOrdered = productsOrdered;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.status = status;
        this.deliveryNotes = deliveryNotes;
        this.lineItems = lineItems;
        this.statusHistory = statusHistory;
        this.createdAt = createdAt;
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

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public List<OrderLineItemResponseDto> getLineItems() {
        return lineItems;
    }

    public List<OrderStatusHistoryResponseDto> getStatusHistory() {
        return statusHistory;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
