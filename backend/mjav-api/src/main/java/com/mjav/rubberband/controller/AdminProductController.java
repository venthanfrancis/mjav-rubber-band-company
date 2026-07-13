package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.ProductRequestDto;
import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponseDto> getAllProducts() {
        return productService.getAllProductsForAdmin();
    }

    @GetMapping("/{productId}")
    public ProductResponseDto getProductById(@PathVariable Long productId) {
        return productService.getProductByIdForAdmin(productId);
    }

    @PostMapping
    public ProductResponseDto createProduct(
            @Valid @RequestBody ProductRequestDto requestDto) {
        return productService.createProductForAdmin(requestDto);
    }

    @PutMapping("/{productId}")
    public ProductResponseDto updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequestDto requestDto) {
        return productService.updateProductForAdmin(productId, requestDto);
    }

    @PatchMapping("/{productId}/status")
    public ProductResponseDto updateProductStatus(
            @PathVariable Long productId,
            @RequestParam boolean active) {
        return productService.updateProductStatusForAdmin(productId, active);
    }
}
