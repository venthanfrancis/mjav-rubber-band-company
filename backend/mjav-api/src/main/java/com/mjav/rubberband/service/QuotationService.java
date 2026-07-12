package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateQuotationRequestDto;
import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.NotFoundException;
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
                .orElseThrow(() -> new NotFoundException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));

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

    public QuotationResponseDto createQuotationForAdmin(CreateQuotationRequestDto requestDto) {
        customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        Quotation quotation = new Quotation(
                requestDto.getCustomerId(),
                requestDto.getEnquiryId(),
                requestDto.getQuotationNumber(),
                requestDto.getProductsQuoted(),
                requestDto.getTotalAmount(),
                requestDto.getCurrency(),
                requestDto.getStatus(),
                requestDto.getNotes());

        Quotation savedQuotation = quotationRepository.save(quotation);

        return mapToResponseDto(savedQuotation);
    }

    public QuotationResponseDto getQuotationByIdForAdmin(Long quotationId) {
        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new NotFoundException("Quotation not found"));

        return mapToResponseDto(quotation);
    }

    public QuotationResponseDto updateQuotationStatusForAdmin(
            Long quotationId,
            QuotationStatus status) {
        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new NotFoundException("Quotation not found"));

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
