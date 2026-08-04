package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminCustomerHistoryDto;
import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.dto.SupportMessageResponseDto;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.entity.SupportMessageStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerHistoryServiceTest {

    @Mock
    private CustomerService customerService;

    @Mock
    private EnquiryService enquiryService;

    @Mock
    private QuotationService quotationService;

    @Mock
    private CustomerOrderService customerOrderService;

    @Mock
    private InvoiceService invoiceService;

    @Mock
    private SupportMessageService supportMessageService;

    private CustomerHistoryService customerHistoryService;

    @BeforeEach
    void setUp() {
        customerHistoryService = new CustomerHistoryService(
                customerService,
                enquiryService,
                quotationService,
                customerOrderService,
                invoiceService,
                supportMessageService);
    }

    @Test
    void getCustomerHistoryForAdminReturnsOnlySelectedCustomerRecords() {
        AdminCustomerResponseDto customer = new AdminCustomerResponseDto(
                25L,
                15L,
                "Maple Packaging Ltd",
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "4165550101",
                "Wholesaler",
                true,
                LocalDateTime.of(2026, 7, 1, 10, 0));

        when(customerService.getCustomerByIdForAdmin(25L)).thenReturn(customer);
        when(enquiryService.getAllEnquiriesForAdmin()).thenReturn(List.of(
                createEnquiry(1L, 25L),
                createEnquiry(2L, 99L)));
        when(quotationService.getAllQuotationsForAdmin()).thenReturn(List.of(
                createQuotation(10L, 25L),
                createQuotation(11L, 99L)));
        when(customerOrderService.getAllOrdersForAdmin()).thenReturn(List.of(
                createOrder(20L, 25L),
                createOrder(21L, 99L)));
        when(invoiceService.getAllInvoicesForAdmin()).thenReturn(List.of(
                createInvoice(30L, 25L),
                createInvoice(31L, 99L)));
        when(supportMessageService.getAllMessagesForAdmin()).thenReturn(List.of(
                createSupportMessage(40L, 25L),
                createSupportMessage(41L, 99L)));

        AdminCustomerHistoryDto history = customerHistoryService.getCustomerHistoryForAdmin(25L);

        assertEquals(25L, history.getCustomer().getCustomerId());
        assertEquals(1, history.getEnquiries().size());
        assertEquals(1L, history.getEnquiries().get(0).getId());
        assertEquals(1, history.getQuotations().size());
        assertEquals(10L, history.getQuotations().get(0).getId());
        assertEquals(1, history.getOrders().size());
        assertEquals(20L, history.getOrders().get(0).getId());
        assertEquals(1, history.getInvoices().size());
        assertEquals(30L, history.getInvoices().get(0).getId());
        assertEquals(1, history.getSupportMessages().size());
        assertEquals(40L, history.getSupportMessages().get(0).getId());
    }

    private EnquiryResponseDto createEnquiry(Long id, Long customerId) {
        return new EnquiryResponseDto(
                id,
                customerId,
                "Raj Kumar",
                "Maple Packaging Ltd",
                "raj@maplepackaging.ca",
                "4165550101",
                "Wholesaler",
                "Natural Rubber Band",
                "Please send pricing.",
                List.of(),
                EnquiryStatus.NEW,
                LocalDateTime.of(2026, 7, 1, 10, 0));
    }

    private QuotationResponseDto createQuotation(Long id, Long customerId) {
        return new QuotationResponseDto(
                id,
                customerId,
                1L,
                "QT-2026-001",
                "Natural Rubber Band - 5 tons",
                new BigDecimal("2100.00"),
                "INR",
                QuotationStatus.SENT,
                "Valid for 15 days.",
                List.of(),
                LocalDateTime.of(2026, 7, 2, 10, 0));
    }

    private OrderResponseDto createOrder(Long id, Long customerId) {
        return new OrderResponseDto(
                id,
                customerId,
                10L,
                "ORD-2026-001",
                "Natural Rubber Band - 5 tons",
                new BigDecimal("2100.00"),
                "INR",
                OrderStatus.CONFIRMED,
                "Deliver to Toronto warehouse.",
                List.of(),
                List.of(),
                LocalDateTime.of(2026, 7, 3, 10, 0));
    }

    private InvoiceResponseDto createInvoice(Long id, Long customerId) {
        return new InvoiceResponseDto(
                id,
                customerId,
                20L,
                "INV-2026-001",
                new BigDecimal("2100.00"),
                "INR",
                InvoiceStatus.ISSUED,
                LocalDate.of(2026, 7, 4),
                LocalDate.of(2026, 8, 3),
                "Payment due in 30 days.",
                List.of(),
                LocalDateTime.of(2026, 7, 4, 10, 0));
    }

    private SupportMessageResponseDto createSupportMessage(Long id, Long customerId) {
        return new SupportMessageResponseDto(
                id,
                customerId,
                "Payment reminder",
                "Please review invoice.",
                SupportMessageStatus.OPEN,
                LocalDateTime.of(2026, 7, 5, 10, 0));
    }
}
