package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateQuotationRequestDto;
import com.mjav.rubberband.dto.CreateQuotationLineItemDto;
import com.mjav.rubberband.dto.QuotationLineItemResponseDto;
import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.QuotationLineItem;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
        return quotationRepository.findAll(PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "createdAt")))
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

        if (requestDto.getLineItems() != null) {
            requestDto.getLineItems()
                    .stream()
                    .map(this::mapToLineItem)
                    .forEach(quotation::addLineItem);
        }

        Quotation savedQuotation = quotationRepository.save(quotation);

        return mapToResponseDto(savedQuotation);
    }

    public QuotationResponseDto getQuotationByIdForAdmin(Long quotationId) {
        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new NotFoundException("Quotation not found"));

        return mapToResponseDto(quotation);
    }

    public QuotationResponseDto updateQuotationForAdmin(
            Long quotationId,
            CreateQuotationRequestDto requestDto) {
        customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new NotFoundException("Quotation not found"));

        quotation.setCustomerId(requestDto.getCustomerId());
        quotation.setEnquiryId(requestDto.getEnquiryId());
        quotation.setQuotationNumber(requestDto.getQuotationNumber());
        quotation.setProductsQuoted(requestDto.getProductsQuoted());
        quotation.setTotalAmount(requestDto.getTotalAmount());
        quotation.setCurrency(requestDto.getCurrency());
        quotation.setStatus(requestDto.getStatus());
        quotation.setNotes(requestDto.getNotes());

        List<QuotationLineItem> replacementLineItems = requestDto.getLineItems() == null
                ? List.of()
                : requestDto.getLineItems()
                        .stream()
                        .map(this::mapToLineItem)
                        .toList();

        quotation.replaceLineItems(replacementLineItems);

        Quotation savedQuotation = quotationRepository.save(quotation);

        return mapToResponseDto(savedQuotation);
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
                quotation.getLineItems()
                        .stream()
                        .map(this::mapToLineItemResponseDto)
                        .toList(),
                quotation.getCreatedAt());
    }

    private QuotationLineItem mapToLineItem(CreateQuotationLineItemDto lineItemDto) {
        return new QuotationLineItem(
                lineItemDto.getProductName(),
                lineItemDto.getColor(),
                lineItemDto.getSize(),
                lineItemDto.getQuantity(),
                lineItemDto.getUnitPrice(),
                lineItemDto.getLineTotal());
    }

    private QuotationLineItemResponseDto mapToLineItemResponseDto(QuotationLineItem lineItem) {
        return new QuotationLineItemResponseDto(
                lineItem.getId(),
                lineItem.getProductName(),
                lineItem.getColor(),
                lineItem.getSize(),
                lineItem.getQuantity(),
                lineItem.getUnitPrice(),
                lineItem.getLineTotal());
    }
}
