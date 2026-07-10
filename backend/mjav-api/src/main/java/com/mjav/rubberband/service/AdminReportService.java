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
import org.springframework.stereotype.Service;

@Service
public class AdminReportService {

    private final CustomerRepository customerRepository;
    private final EnquiryRepository enquiryRepository;
    private final QuotationRepository quotationRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final InvoiceRepository invoiceRepository;

    public AdminReportService(
            CustomerRepository customerRepository,
            EnquiryRepository enquiryRepository,
            QuotationRepository quotationRepository,
            CustomerOrderRepository customerOrderRepository,
            InvoiceRepository invoiceRepository) {
        this.customerRepository = customerRepository;
        this.enquiryRepository = enquiryRepository;
        this.quotationRepository = quotationRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public AdminReportSummaryDto getSummary() {
        return new AdminReportSummaryDto(
                customerRepository.count(),
                enquiryRepository.count(),
                quotationRepository.count(),
                customerOrderRepository.count(),
                invoiceRepository.count(),
                enquiryRepository.countByStatus(EnquiryStatus.NEW),
                quotationRepository.countByStatus(QuotationStatus.ACCEPTED),
                customerOrderRepository.countByStatus(OrderStatus.DELIVERED),
                invoiceRepository.countByStatus(InvoiceStatus.ISSUED));
    }
}
