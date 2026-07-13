package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminCustomerHistoryDto;
import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.dto.SupportMessageResponseDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerHistoryService {

    private final CustomerService customerService;
    private final EnquiryService enquiryService;
    private final QuotationService quotationService;
    private final CustomerOrderService customerOrderService;
    private final InvoiceService invoiceService;
    private final SupportMessageService supportMessageService;

    public CustomerHistoryService(
            CustomerService customerService,
            EnquiryService enquiryService,
            QuotationService quotationService,
            CustomerOrderService customerOrderService,
            InvoiceService invoiceService,
            SupportMessageService supportMessageService) {
        this.customerService = customerService;
        this.enquiryService = enquiryService;
        this.quotationService = quotationService;
        this.customerOrderService = customerOrderService;
        this.invoiceService = invoiceService;
        this.supportMessageService = supportMessageService;
    }

    public AdminCustomerHistoryDto getCustomerHistoryForAdmin(Long customerId) {
        AdminCustomerResponseDto customer = customerService.getCustomerByIdForAdmin(customerId);

        List<EnquiryResponseDto> enquiries = enquiryService.getAllEnquiriesForAdmin()
                .stream()
                .filter(enquiry -> customerId.equals(enquiry.getCustomerId()))
                .toList();

        List<QuotationResponseDto> quotations = quotationService.getAllQuotationsForAdmin()
                .stream()
                .filter(quotation -> customerId.equals(quotation.getCustomerId()))
                .toList();

        List<OrderResponseDto> orders = customerOrderService.getAllOrdersForAdmin()
                .stream()
                .filter(order -> customerId.equals(order.getCustomerId()))
                .toList();

        List<InvoiceResponseDto> invoices = invoiceService.getAllInvoicesForAdmin()
                .stream()
                .filter(invoice -> customerId.equals(invoice.getCustomerId()))
                .toList();

        List<SupportMessageResponseDto> supportMessages = supportMessageService.getAllMessagesForAdmin()
                .stream()
                .filter(message -> customerId.equals(message.getCustomerId()))
                .toList();

        return new AdminCustomerHistoryDto(
                customer,
                enquiries,
                quotations,
                orders,
                invoices,
                supportMessages);
    }
}
