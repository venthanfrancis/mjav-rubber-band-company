package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.CreateQuotationRequestDto;
import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.service.QuotationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/quotations")
public class AdminQuotationController {

    private final QuotationService quotationService;

    public AdminQuotationController(QuotationService quotationService) {
        this.quotationService = quotationService;
    }

    @GetMapping
    public List<QuotationResponseDto> getAllQuotations() {
        return quotationService.getAllQuotationsForAdmin();
    }

    @PostMapping
    public QuotationResponseDto createQuotation(
            @Valid @RequestBody CreateQuotationRequestDto requestDto) {
        return quotationService.createQuotationForAdmin(requestDto);
    }

    @GetMapping("/{quotationId}")
    public QuotationResponseDto getQuotationById(@PathVariable Long quotationId) {
        return quotationService.getQuotationByIdForAdmin(quotationId);
    }

    @PutMapping("/{quotationId}")
    public QuotationResponseDto updateQuotation(
            @PathVariable Long quotationId,
            @Valid @RequestBody CreateQuotationRequestDto requestDto) {
        return quotationService.updateQuotationForAdmin(quotationId, requestDto);
    }

    @PatchMapping("/{quotationId}/status")
    public QuotationResponseDto updateQuotationStatus(
            @PathVariable Long quotationId,
            @RequestParam QuotationStatus status) {
        return quotationService.updateQuotationStatusForAdmin(quotationId, status);
    }
}
