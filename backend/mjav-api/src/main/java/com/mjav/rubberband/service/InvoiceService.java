package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.InvoiceRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository) {
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    public List<InvoiceResponseDto> getCurrentCustomerInvoices(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Customer profile not found"));

        return invoiceRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::mapToResponseDto)
                .toList();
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
                invoice.getCreatedAt());
    }
}
