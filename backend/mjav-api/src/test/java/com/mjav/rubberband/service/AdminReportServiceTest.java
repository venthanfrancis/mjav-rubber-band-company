package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminReportDetailsDto;
import com.mjav.rubberband.dto.AdminReportSummaryDto;
import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.EnquiryProductItem;
import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.EnquiryRepository;
import com.mjav.rubberband.repository.InvoiceRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminReportServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private EnquiryRepository enquiryRepository;

    @Mock
    private QuotationRepository quotationRepository;

    @Mock
    private CustomerOrderRepository customerOrderRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    private AdminReportService adminReportService;

    @BeforeEach
    void setUp() {
        adminReportService = new AdminReportService(
                customerRepository,
                enquiryRepository,
                quotationRepository,
                customerOrderRepository,
                invoiceRepository);
    }

    @Test
    void getSummaryReturnsCountsFromRepositories() {
        when(customerRepository.count()).thenReturn(6L);
        when(enquiryRepository.count()).thenReturn(7L);
        when(quotationRepository.count()).thenReturn(2L);
        when(customerOrderRepository.count()).thenReturn(3L);
        when(invoiceRepository.count()).thenReturn(4L);
        when(enquiryRepository.countByStatus(EnquiryStatus.NEW)).thenReturn(5L);
        when(quotationRepository.countByStatus(QuotationStatus.ACCEPTED)).thenReturn(1L);
        when(customerOrderRepository.countByStatus(OrderStatus.DELIVERED)).thenReturn(2L);
        when(invoiceRepository.countByStatus(InvoiceStatus.ISSUED)).thenReturn(3L);

        AdminReportSummaryDto summary = adminReportService.getSummary();

        assertEquals(6L, summary.getTotalCustomers());
        assertEquals(7L, summary.getTotalEnquiries());
        assertEquals(2L, summary.getTotalQuotations());
        assertEquals(3L, summary.getTotalOrders());
        assertEquals(4L, summary.getTotalInvoices());
        assertEquals(5L, summary.getPendingEnquiries());
        assertEquals(1L, summary.getApprovedQuotations());
        assertEquals(2L, summary.getCompletedOrders());
        assertEquals(3L, summary.getOutstandingInvoices());
    }

    @Test
    void getDetailsReturnsProductDemandAndOutstandingInvoices() {
        Enquiry firstEnquiry = new Enquiry(
                "Raj Kumar",
                "Maple Packaging Ltd",
                "raj@maplepackaging.ca",
                "4165550101",
                "Wholesaler",
                "Natural Rubber Band",
                "Please send pricing.");
        firstEnquiry.addProductItem(new EnquiryProductItem(
                "Natural Rubber Band",
                "Natural",
                "Large",
                "5 tons"));

        Enquiry secondEnquiry = new Enquiry(
                "Maya Shah",
                "North Supply Ltd",
                "maya@northsupply.ca",
                "4165550102",
                "Distributor",
                "Red Rubber Band",
                "Please send pricing.");
        secondEnquiry.addProductItem(new EnquiryProductItem(
                "Natural Rubber Band",
                "Natural",
                "Medium",
                "2 tons"));
        secondEnquiry.addProductItem(new EnquiryProductItem(
                "Red Rubber Band",
                "Red",
                "Large",
                "1 ton"));

        Invoice issuedInvoice = new Invoice(
                25L,
                201L,
                "INV-2026-001",
                new BigDecimal("2100.00"),
                "INR",
                InvoiceStatus.ISSUED,
                LocalDate.of(2026, 7, 12),
                LocalDate.of(2026, 8, 11),
                "Payment due.");

        ReflectionTestUtils.setField(issuedInvoice, "id", 300L);

        when(enquiryRepository.findAll()).thenReturn(List.of(firstEnquiry, secondEnquiry));
        when(invoiceRepository.findByStatusInOrderByDueDateAsc(List.of(InvoiceStatus.ISSUED, InvoiceStatus.OVERDUE)))
                .thenReturn(List.of(issuedInvoice));

        AdminReportDetailsDto details = adminReportService.getDetails();

        assertEquals(2, details.getProductDemand().size());
        assertEquals("Natural Rubber Band", details.getProductDemand().get(0).getProductName());
        assertEquals(2L, details.getProductDemand().get(0).getRequestCount());
        assertEquals(67, details.getProductDemand().get(0).getPercentage());
        assertEquals("Red Rubber Band", details.getProductDemand().get(1).getProductName());
        assertEquals(1, details.getOutstandingInvoices().size());
        assertEquals("INV-2026-001", details.getOutstandingInvoices().get(0).getInvoiceNumber());
        assertEquals(new BigDecimal("2100.00"), details.getOutstandingInvoices().get(0).getTotalAmount());
    }
}
