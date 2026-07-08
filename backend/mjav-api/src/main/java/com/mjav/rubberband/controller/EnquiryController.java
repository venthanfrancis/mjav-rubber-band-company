package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.CreateEnquiryRequestDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.dto.UpdateEnquiryStatusRequestDto;
import com.mjav.rubberband.service.EnquiryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enquiries")
@CrossOrigin(origins = "http://localhost:4200")
public class EnquiryController {

    private final EnquiryService enquiryService;

    public EnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @PostMapping
    public EnquiryResponseDto createEnquiry(@Valid @RequestBody CreateEnquiryRequestDto requestDto) {
        return enquiryService.createEnquiry(requestDto);
    }

    @GetMapping
    public List<EnquiryResponseDto> getAllEnquiries() {
        return enquiryService.getAllEnquiries();
    }

    @GetMapping("/{id}")
    public EnquiryResponseDto getEnquiryById(@PathVariable Long id) {
        return enquiryService.getEnquiryById(id);
    }

    @PatchMapping("/{id}/status")
    public EnquiryResponseDto updateEnquiryStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEnquiryStatusRequestDto requestDto) {
        return enquiryService.updateEnquiryStatus(id, requestDto.getStatus());
    }

    @PostMapping("/{id}/convert-to-customer")
    public CustomerResponseDto convertEnquiryToCustomer(@PathVariable Long id) {
        return enquiryService.convertEnquiryToCustomer(id);
    }
}
