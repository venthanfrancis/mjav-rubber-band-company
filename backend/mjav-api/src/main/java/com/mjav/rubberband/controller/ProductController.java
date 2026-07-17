package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.service.ProductCataloguePdfService;
import com.mjav.rubberband.service.ProductService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ProductCataloguePdfService productCataloguePdfService;

    public ProductController(
            ProductService productService,
            ProductCataloguePdfService productCataloguePdfService) {
        this.productService = productService;
        this.productCataloguePdfService = productCataloguePdfService;
    }

    @GetMapping
    public List<ProductResponseDto> getProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) String sort) {
        return productService.searchActiveProducts(search, color, size, sort);
    }

    @GetMapping("/catalogue.pdf")
    public ResponseEntity<byte[]> downloadProductCatalogue() {
        byte[] cataloguePdf = productCataloguePdfService.generateCataloguePdf(productService.getActiveProducts());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"mjav-product-catalogue.pdf\"")
                .body(cataloguePdf);
    }

    @GetMapping("/{slug}")
    public ProductResponseDto getProductBySlug(@PathVariable String slug) {
        return productService.getProductBySlug(slug);
    }
}
