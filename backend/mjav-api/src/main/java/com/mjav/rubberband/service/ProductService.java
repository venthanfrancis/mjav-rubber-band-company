package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponseDto> getActiveProducts() {
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public List<ProductResponseDto> getAllProductsForAdmin() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public ProductResponseDto getProductByIdForAdmin(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        return mapToResponseDto(product);
    }

    public ProductResponseDto getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        return mapToResponseDto(product);
    }

    private ProductResponseDto mapToResponseDto(Product product) {
        return new ProductResponseDto(
                product.getId(),
                product.getProductName(),
                product.getSlug(),
                product.getDescription(),
                product.getAvailableColors(),
                product.getAvailableSizes(),
                product.getBestFor(),
                product.getImageUrl(),
                product.isActive());
    }
}
