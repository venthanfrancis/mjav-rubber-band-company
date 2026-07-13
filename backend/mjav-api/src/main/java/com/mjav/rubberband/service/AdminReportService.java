package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminReportDetailsDto;
import com.mjav.rubberband.dto.AdminReportSummaryDto;
import com.mjav.rubberband.dto.OutstandingInvoiceReportDto;
import com.mjav.rubberband.dto.ProductDemandReportDto;
import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.EnquiryProductItem;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.EnquiryRepository;
import com.mjav.rubberband.repository.InvoiceRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    public AdminReportDetailsDto getDetails() {
        List<ProductDemandReportDto> productDemand = buildProductDemandReport();

        List<OutstandingInvoiceReportDto> outstandingInvoices = invoiceRepository
                .findByStatusInOrderByDueDateAsc(List.of(InvoiceStatus.ISSUED, InvoiceStatus.OVERDUE))
                .stream()
                .map(this::mapToOutstandingInvoiceReportDto)
                .toList();

        return new AdminReportDetailsDto(productDemand, outstandingInvoices);
    }

    private List<ProductDemandReportDto> buildProductDemandReport() {
        Map<String, Long> productCounts = new LinkedHashMap<>();

        for (Enquiry enquiry : enquiryRepository.findAll()) {
            if (!enquiry.getProductItems().isEmpty()) {
                for (EnquiryProductItem productItem : enquiry.getProductItems()) {
                    incrementProductCount(productCounts, productItem.getProductName());
                }
            } else {
                incrementProductCount(productCounts, enquiry.getProductsRequired());
            }
        }

        long totalRequests = productCounts.values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();

        return productCounts.entrySet()
                .stream()
                .sorted(
                        Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue)
                                .reversed()
                                .thenComparing(Map.Entry::getKey))
                .map(entry -> new ProductDemandReportDto(
                        entry.getKey(),
                        entry.getValue(),
                        calculatePercentage(entry.getValue(), totalRequests)))
                .toList();
    }

    private void incrementProductCount(Map<String, Long> productCounts, String productName) {
        if (productName == null || productName.isBlank()) {
            return;
        }

        String cleanedProductName = productName.trim();

        productCounts.put(
                cleanedProductName,
                productCounts.getOrDefault(cleanedProductName, 0L) + 1);
    }

    private int calculatePercentage(long count, long total) {
        if (total == 0) {
            return 0;
        }

        return (int) Math.round((count * 100.0) / total);
    }

    private OutstandingInvoiceReportDto mapToOutstandingInvoiceReportDto(Invoice invoice) {
        return new OutstandingInvoiceReportDto(
                invoice.getId(),
                invoice.getCustomerId(),
                invoice.getInvoiceNumber(),
                invoice.getTotalAmount(),
                invoice.getCurrency(),
                invoice.getStatus(),
                invoice.getDueDate());
    }
}
