package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.ProductResponseDto;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductCataloguePdfServiceTest {

    private final ProductCataloguePdfService productCataloguePdfService = new ProductCataloguePdfService();

    @Test
    void generateCataloguePdfReturnsPdfBytes() {
        ProductResponseDto product = new ProductResponseDto(
                1L,
                "Natural Rubber Band",
                "natural-rubber-band",
                "Bulk natural rubber bands for wholesale packaging buyers.",
                "Natural, Amber",
                "Medium, Large, Custom bulk sizes",
                "Wholesale packaging, bundling, distribution",
                "/assets/images/products/natural-rubber-band.jpg",
                true);

        byte[] pdf = productCataloguePdfService.generateCataloguePdf(List.of(product));

        assertTrue(pdf.length > 0);
        assertTrue(new String(pdf, 0, 4, StandardCharsets.US_ASCII).startsWith("%PDF"));
    }
}
