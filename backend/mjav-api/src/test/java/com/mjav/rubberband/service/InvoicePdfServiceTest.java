package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.InvoiceLineItemResponseDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.entity.InvoiceStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class InvoicePdfServiceTest {

    private final InvoicePdfService invoicePdfService = new InvoicePdfService();

    @Test
    void generateInvoicePdfReturnsPdfBytes() {
        InvoiceResponseDto invoice = new InvoiceResponseDto(
                300L,
                25L,
                201L,
                "INV-2026-002",
                new BigDecimal("2100.00"),
                "INR",
                InvoiceStatus.ISSUED,
                LocalDate.of(2026, 7, 11),
                LocalDate.of(2026, 8, 10),
                "Payment due in 30 days.",
                List.of(new InvoiceLineItemResponseDto(
                        1L,
                        "Natural Rubber Band",
                        "Natural",
                        "Large",
                        "5 tons",
                        new BigDecimal("350.00"),
                        new BigDecimal("2100.00"))),
                LocalDateTime.of(2026, 7, 11, 13, 45));

        byte[] pdf = invoicePdfService.generateInvoicePdf(invoice);

        assertTrue(pdf.length > 0);
        assertTrue(new String(pdf, 0, 4, StandardCharsets.US_ASCII).startsWith("%PDF"));
    }
}
