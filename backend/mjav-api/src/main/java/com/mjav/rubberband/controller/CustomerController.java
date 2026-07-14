package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.CustomerEnquiryRequestDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.dto.SupportMessageRequestDto;
import com.mjav.rubberband.dto.SupportMessageResponseDto;
import com.mjav.rubberband.dto.UpdateCustomerRequestDto;
import com.mjav.rubberband.service.CustomerService;
import com.mjav.rubberband.service.CustomerOrderService;
import com.mjav.rubberband.service.EnquiryService;
import com.mjav.rubberband.service.InvoicePdfService;
import com.mjav.rubberband.service.InvoiceService;
import com.mjav.rubberband.service.QuotationService;
import com.mjav.rubberband.service.SupportMessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CustomerController {

    private final CustomerService customerService;
    private final EnquiryService enquiryService;
    private final QuotationService quotationService;
    private final CustomerOrderService customerOrderService;
    private final InvoiceService invoiceService;
    private final InvoicePdfService invoicePdfService;
    private final SupportMessageService supportMessageService;

    public CustomerController(
            CustomerService customerService,
            EnquiryService enquiryService,
            QuotationService quotationService,
            CustomerOrderService customerOrderService,
            InvoiceService invoiceService,
            InvoicePdfService invoicePdfService,
            SupportMessageService supportMessageService) {
        this.customerService = customerService;
        this.enquiryService = enquiryService;
        this.quotationService = quotationService;
        this.customerOrderService = customerOrderService;
        this.invoiceService = invoiceService;
        this.invoicePdfService = invoicePdfService;
        this.supportMessageService = supportMessageService;
    }

    @GetMapping("/api/customers/me")
    public CustomerResponseDto getCurrentCustomerProfile(Authentication authentication) {
        return customerService.getCurrentCustomerProfile(authentication.getName());
    }

    @PutMapping("/api/customers/me")
    public CustomerResponseDto updateCurrentCustomerProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateCustomerRequestDto requestDto) {
        return customerService.updateCurrentCustomerProfile(authentication.getName(), requestDto);
    }

    @GetMapping("/api/customers/me/enquiries")
    public List<EnquiryResponseDto> getCurrentCustomerEnquiries(Authentication authentication) {
        return enquiryService.getCurrentCustomerEnquiries(authentication.getName());
    }

    @PostMapping("/api/customers/me/enquiries")
    public EnquiryResponseDto createCurrentCustomerEnquiry(
            Authentication authentication,
            @Valid @RequestBody CustomerEnquiryRequestDto requestDto) {
        return enquiryService.createCurrentCustomerEnquiry(
                authentication.getName(),
                requestDto);
    }

    @GetMapping("/api/customers/me/quotations")
    public List<QuotationResponseDto> getCurrentCustomerQuotations(Authentication authentication) {
        return quotationService.getCurrentCustomerQuotations(authentication.getName());
    }

    @GetMapping("/api/customers/me/orders")
    public List<OrderResponseDto> getCurrentCustomerOrders(Authentication authentication) {
        return customerOrderService.getCurrentCustomerOrders(authentication.getName());
    }

    @PostMapping("/api/customers/me/quotations/{quotationId}/confirm")
    public OrderResponseDto confirmCurrentCustomerQuotation(
            Authentication authentication,
            @PathVariable Long quotationId) {
        return customerOrderService.confirmQuotationForCurrentCustomer(
                quotationId,
                authentication.getName());
    }

    @GetMapping("/api/customers/me/invoices")
    public List<InvoiceResponseDto> getCurrentCustomerInvoices(Authentication authentication) {
        return invoiceService.getCurrentCustomerInvoices(authentication.getName());
    }

    @GetMapping("/api/customers/me/invoices/{invoiceId}/pdf")
    public ResponseEntity<byte[]> downloadCurrentCustomerInvoicePdf(
            Authentication authentication,
            @PathVariable Long invoiceId) {
        InvoiceResponseDto invoice = invoiceService.getInvoiceByIdForCurrentCustomer(
                invoiceId,
                authentication.getName());
        byte[] pdf = invoicePdfService.generateInvoicePdf(invoice);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + invoice.getInvoiceNumber() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/api/customers/me/messages")
    public List<SupportMessageResponseDto> getCurrentCustomerMessages(Authentication authentication) {
        return supportMessageService.getCurrentCustomerMessages(authentication.getName());
    }

    @PostMapping("/api/customers/me/messages")
    public SupportMessageResponseDto createCurrentCustomerMessage(
            Authentication authentication,
            @Valid @RequestBody SupportMessageRequestDto requestDto) {
        return supportMessageService.createCurrentCustomerMessage(
                authentication.getName(),
                requestDto);
    }
}
