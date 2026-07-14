package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.service.EnquiryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/enquiries")
public class AdminEnquiryController {

    private final EnquiryService enquiryService;

    public AdminEnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @GetMapping
    public List<EnquiryResponseDto> getAllEnquiries() {
        return enquiryService.getAllEnquiriesForAdmin();
    }

    @GetMapping("/{enquiryId}")
    public EnquiryResponseDto getEnquiryById(@PathVariable Long enquiryId) {
        return enquiryService.getEnquiryByIdForAdmin(enquiryId);
    }

    @PatchMapping("/{enquiryId}/status")
    public EnquiryResponseDto updateEnquiryStatus(
            @PathVariable Long enquiryId,
            @RequestParam EnquiryStatus status) {
        return enquiryService.updateEnquiryStatusForAdmin(enquiryId, status);
    }

    @PostMapping("/{enquiryId}/convert-to-customer")
    public CustomerResponseDto convertEnquiryToCustomer(@PathVariable Long enquiryId) {
        return enquiryService.convertEnquiryToCustomer(enquiryId);
    }

    @PostMapping("/{enquiryId}/link-customer")
    public EnquiryResponseDto linkEnquiryToCustomer(
            @PathVariable Long enquiryId,
            @RequestParam Long customerId) {
        return enquiryService.linkEnquiryToCustomerForAdmin(enquiryId, customerId);
    }
}
