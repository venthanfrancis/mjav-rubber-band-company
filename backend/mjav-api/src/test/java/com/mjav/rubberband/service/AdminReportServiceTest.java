package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminReportSummaryDto;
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
}
