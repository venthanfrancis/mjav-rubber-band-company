package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.QuotationStatus;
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

    public List<QuotationResponseDto> getAllQuotationsForAdmin() {
        return quotationRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public QuotationResponseDto getQuotationByIdForAdmin(Long quotationId) {
        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new RuntimeException("Quotation not found"));

        return mapToResponseDto(quotation);
    }

    public QuotationResponseDto updateQuotationStatusForAdmin(
            Long quotationId,
            QuotationStatus status) {
        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new RuntimeException("Quotation not found"));

        quotation.setStatus(status);

        Quotation savedQuotation = quotationRepository.save(quotation);

        return mapToResponseDto(savedQuotation);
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
