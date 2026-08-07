package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateInvoiceRequestDto;
import com.mjav.rubberband.dto.CreateInvoiceLineItemDto;
import com.mjav.rubberband.dto.InvoiceLineItemResponseDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.InvoiceLineItem;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.InvoiceRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository customerOrderRepository;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository,
            CustomerOrderRepository customerOrderRepository) {
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.customerOrderRepository = customerOrderRepository;
    }

    public List<InvoiceResponseDto> getCurrentCustomerInvoices(String email) {
        Customer customer = getCustomerByEmail(email);

        return invoiceRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public List<InvoiceResponseDto> getAllInvoicesForAdmin() {
        return invoiceRepository.findAll(PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public InvoiceResponseDto createInvoiceForAdmin(CreateInvoiceRequestDto requestDto) {
        customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        CustomerOrder order = customerOrderRepository.findById(requestDto.getOrderId())
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (!order.getCustomerId().equals(requestDto.getCustomerId())) {
            throw new BadRequestException("Order does not belong to customer");
        }

        Invoice invoice = new Invoice(
                requestDto.getCustomerId(),
                requestDto.getOrderId(),
                requestDto.getInvoiceNumber(),
                requestDto.getTotalAmount(),
                requestDto.getCurrency(),
                requestDto.getStatus(),
                requestDto.getInvoiceDate(),
                requestDto.getDueDate(),
                requestDto.getNotes());

        if (requestDto.getLineItems() != null) {
            requestDto.getLineItems()
                    .stream()
                    .map(this::mapToLineItem)
                    .forEach(invoice::addLineItem);
        }

        Invoice savedInvoice = invoiceRepository.save(invoice);

        return mapToResponseDto(savedInvoice);
    }

    public InvoiceResponseDto getInvoiceByIdForAdmin(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));

        return mapToResponseDto(invoice);
    }

    public InvoiceResponseDto getInvoiceByIdForCurrentCustomer(Long invoiceId, String email) {
        Customer customer = getCustomerByEmail(email);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));

        if (!invoice.getCustomerId().equals(customer.getId())) {
            throw new NotFoundException("Invoice not found");
        }

        return mapToResponseDto(invoice);
    }

    public InvoiceResponseDto updateInvoiceStatusForAdmin(Long invoiceId, InvoiceStatus status) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));

        invoice.setStatus(status);

        Invoice savedInvoice = invoiceRepository.save(invoice);

        return mapToResponseDto(savedInvoice);
    }

    public InvoiceResponseDto updateInvoiceForAdmin(Long invoiceId, CreateInvoiceRequestDto requestDto) {
        customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        CustomerOrder order = customerOrderRepository.findById(requestDto.getOrderId())
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (!order.getCustomerId().equals(requestDto.getCustomerId())) {
            throw new BadRequestException("Order does not belong to customer");
        }

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));

        invoice.setCustomerId(requestDto.getCustomerId());
        invoice.setOrderId(requestDto.getOrderId());
        invoice.setInvoiceNumber(requestDto.getInvoiceNumber());
        invoice.setTotalAmount(requestDto.getTotalAmount());
        invoice.setCurrency(requestDto.getCurrency());
        invoice.setStatus(requestDto.getStatus());
        invoice.setInvoiceDate(requestDto.getInvoiceDate());
        invoice.setDueDate(requestDto.getDueDate());
        invoice.setNotes(requestDto.getNotes());

        if (requestDto.getLineItems() != null) {
            invoice.replaceLineItems(requestDto.getLineItems()
                    .stream()
                    .map(this::mapToLineItem)
                    .toList());
        }

        Invoice savedInvoice = invoiceRepository.save(invoice);

        return mapToResponseDto(savedInvoice);
    }

    private InvoiceResponseDto mapToResponseDto(Invoice invoice) {
        return new InvoiceResponseDto(
                invoice.getId(),
                invoice.getCustomerId(),
                invoice.getOrderId(),
                invoice.getInvoiceNumber(),
                invoice.getTotalAmount(),
                invoice.getCurrency(),
                invoice.getStatus(),
                invoice.getInvoiceDate(),
                invoice.getDueDate(),
                invoice.getNotes(),
                invoice.getLineItems()
                        .stream()
                        .map(this::mapToLineItemResponseDto)
                        .toList(),
                invoice.getCreatedAt());
    }

    private InvoiceLineItem mapToLineItem(CreateInvoiceLineItemDto lineItemDto) {
        return new InvoiceLineItem(
                lineItemDto.getProductName(),
                lineItemDto.getColor(),
                lineItemDto.getSize(),
                lineItemDto.getQuantity(),
                lineItemDto.getUnitPrice(),
                lineItemDto.getLineTotal());
    }

    private InvoiceLineItemResponseDto mapToLineItemResponseDto(InvoiceLineItem lineItem) {
        return new InvoiceLineItemResponseDto(
                lineItem.getId(),
                lineItem.getProductName(),
                lineItem.getColor(),
                lineItem.getSize(),
                lineItem.getQuantity(),
                lineItem.getUnitPrice(),
                lineItem.getLineTotal());
    }

    private Customer getCustomerByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));
    }
}
