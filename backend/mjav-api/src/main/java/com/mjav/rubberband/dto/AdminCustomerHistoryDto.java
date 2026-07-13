package com.mjav.rubberband.dto;

import java.util.List;

public class AdminCustomerHistoryDto {

    private AdminCustomerResponseDto customer;
    private List<EnquiryResponseDto> enquiries;
    private List<QuotationResponseDto> quotations;
    private List<OrderResponseDto> orders;
    private List<InvoiceResponseDto> invoices;
    private List<SupportMessageResponseDto> supportMessages;

    public AdminCustomerHistoryDto(
            AdminCustomerResponseDto customer,
            List<EnquiryResponseDto> enquiries,
            List<QuotationResponseDto> quotations,
            List<OrderResponseDto> orders,
            List<InvoiceResponseDto> invoices,
            List<SupportMessageResponseDto> supportMessages) {
        this.customer = customer;
        this.enquiries = enquiries;
        this.quotations = quotations;
        this.orders = orders;
        this.invoices = invoices;
        this.supportMessages = supportMessages;
    }

    public AdminCustomerResponseDto getCustomer() {
        return customer;
    }

    public List<EnquiryResponseDto> getEnquiries() {
        return enquiries;
    }

    public List<QuotationResponseDto> getQuotations() {
        return quotations;
    }

    public List<OrderResponseDto> getOrders() {
        return orders;
    }

    public List<InvoiceResponseDto> getInvoices() {
        return invoices;
    }

    public List<SupportMessageResponseDto> getSupportMessages() {
        return supportMessages;
    }
}
