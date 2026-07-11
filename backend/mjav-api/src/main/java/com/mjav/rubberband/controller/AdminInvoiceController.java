package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.CreateInvoiceRequestDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/invoices")
public class AdminInvoiceController {

    private final InvoiceService invoiceService;

    public AdminInvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public List<InvoiceResponseDto> getAllInvoices() {
        return invoiceService.getAllInvoicesForAdmin();
    }

    @PostMapping
    public InvoiceResponseDto createInvoice(
            @Valid @RequestBody CreateInvoiceRequestDto requestDto) {
        return invoiceService.createInvoiceForAdmin(requestDto);
    }

    @GetMapping("/{invoiceId}")
    public InvoiceResponseDto getInvoiceById(@PathVariable Long invoiceId) {
        return invoiceService.getInvoiceByIdForAdmin(invoiceId);
    }

    @PatchMapping("/{invoiceId}/status")
    public InvoiceResponseDto updateInvoiceStatus(
            @PathVariable Long invoiceId,
            @RequestParam InvoiceStatus status) {
        return invoiceService.updateInvoiceStatusForAdmin(invoiceId, status);
    }
}
