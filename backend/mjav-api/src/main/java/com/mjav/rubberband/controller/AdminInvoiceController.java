package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.CreateInvoiceRequestDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.dto.SupportMessageResponseDto;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.service.InvoicePdfService;
import com.mjav.rubberband.service.InvoiceService;
import com.mjav.rubberband.service.SupportMessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/admin/invoices")
public class AdminInvoiceController {

    private final InvoiceService invoiceService;
    private final InvoicePdfService invoicePdfService;
    private final SupportMessageService supportMessageService;

    public AdminInvoiceController(
            InvoiceService invoiceService,
            InvoicePdfService invoicePdfService,
            SupportMessageService supportMessageService) {
        this.invoiceService = invoiceService;
        this.invoicePdfService = invoicePdfService;
        this.supportMessageService = supportMessageService;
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

    @PutMapping("/{invoiceId}")
    public InvoiceResponseDto updateInvoice(
            @PathVariable Long invoiceId,
            @Valid @RequestBody CreateInvoiceRequestDto requestDto) {
        return invoiceService.updateInvoiceForAdmin(invoiceId, requestDto);
    }

    @GetMapping("/{invoiceId}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable Long invoiceId) {
        InvoiceResponseDto invoice = invoiceService.getInvoiceByIdForAdmin(invoiceId);
        byte[] pdf = invoicePdfService.generateInvoicePdf(invoice);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + invoice.getInvoiceNumber() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/{invoiceId}/reminder")
    public SupportMessageResponseDto sendInvoiceReminder(@PathVariable Long invoiceId) {
        InvoiceResponseDto invoice = invoiceService.getInvoiceByIdForAdmin(invoiceId);

        return supportMessageService.createInvoiceReminderForAdmin(invoice);
    }

    @PatchMapping("/{invoiceId}/status")
    public InvoiceResponseDto updateInvoiceStatus(
            @PathVariable Long invoiceId,
            @RequestParam InvoiceStatus status) {
        return invoiceService.updateInvoiceStatusForAdmin(invoiceId, status);
    }
}
