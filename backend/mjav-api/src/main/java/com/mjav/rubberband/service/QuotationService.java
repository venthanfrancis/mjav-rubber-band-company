package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuotationService {

    private final QuotationRepository quotationRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public QuotationService(
            QuotationRepository quotationRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository) {
        this.quotationRepository = quotationRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    public List<QuotationResponseDto> getCurrentCustomerQuotations(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Customer profile not found"));

        return quotationRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    private QuotationResponseDto mapToResponseDto(Quotation quotation) {
        return new QuotationResponseDto(
                quotation.getId(),
                quotation.getCustomerId(),
                quotation.getEnquiryId(),
                quotation.getQuotationNumber(),
                quotation.getProductsQuoted(),
                quotation.getTotalAmount(),
                quotation.getCurrency(),
                quotation.getStatus(),
                quotation.getNotes(),
                quotation.getCreatedAt());
    }
}
