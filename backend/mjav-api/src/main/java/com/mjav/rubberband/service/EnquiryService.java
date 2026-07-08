package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateEnquiryRequestDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.repository.EnquiryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnquiryService {

    private final EnquiryRepository enquiryRepository;

    public EnquiryService(EnquiryRepository enquiryRepository) {
        this.enquiryRepository = enquiryRepository;
    }

    public EnquiryResponseDto createEnquiry(CreateEnquiryRequestDto requestDto) {
        Enquiry enquiry = new Enquiry(
                requestDto.getFullName(),
                requestDto.getCompanyName(),
                requestDto.getEmailAddress(),
                requestDto.getPhoneNumber(),
                requestDto.getCompanyType(),
                requestDto.getProductsRequired(),
                requestDto.getMessage());

        Enquiry savedEnquiry = enquiryRepository.save(enquiry);

        return mapToResponseDto(savedEnquiry);
    }

    public List<EnquiryResponseDto> getAllEnquiries() {
        return enquiryRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public EnquiryResponseDto getEnquiryById(Long id) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enquiry not found"));

        return mapToResponseDto(enquiry);
    }

    private EnquiryResponseDto mapToResponseDto(Enquiry enquiry) {
        return new EnquiryResponseDto(
                enquiry.getId(),
                enquiry.getCustomerId(),
                enquiry.getFullName(),
                enquiry.getCompanyName(),
                enquiry.getEmailAddress(),
                enquiry.getPhoneNumber(),
                enquiry.getCompanyType(),
                enquiry.getProductsRequired(),
                enquiry.getMessage(),
                enquiry.getStatus(),
                enquiry.getCreatedAt());
    }

    public EnquiryResponseDto updateEnquiryStatus(Long id, EnquiryStatus status) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enquiry not found"));

        enquiry.setStatus(status);

        Enquiry savedEnquiry = enquiryRepository.save(enquiry);

        return mapToResponseDto(savedEnquiry);
    }
}