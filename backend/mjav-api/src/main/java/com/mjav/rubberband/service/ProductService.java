package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.ProductRequestDto;
import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.exception.BadRequestException;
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

    public ProductResponseDto createProductForAdmin(ProductRequestDto requestDto) {
        String slug = normalizeSlug(requestDto.getSlug());

        if (productRepository.existsBySlug(slug)) {
            throw new BadRequestException("Product slug already exists");
        }

        Product product = new Product(
                requestDto.getProductName().trim(),
                slug,
                requestDto.getDescription().trim(),
                cleanOptionalText(requestDto.getAvailableColors()),
                cleanOptionalText(requestDto.getAvailableSizes()),
                cleanOptionalText(requestDto.getBestFor()),
                cleanOptionalText(requestDto.getImageUrl()));

        product.setActive(requestDto.isActive());

        Product savedProduct = productRepository.save(product);

        return mapToResponseDto(savedProduct);
    }

    public ProductResponseDto updateProductForAdmin(Long productId, ProductRequestDto requestDto) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        String slug = normalizeSlug(requestDto.getSlug());
        productRepository.findBySlug(slug)
                .filter(existingProduct -> !existingProduct.getId().equals(productId))
                .ifPresent(existingProduct -> {
                    throw new BadRequestException("Product slug already exists");
                });

        product.setProductName(requestDto.getProductName().trim());
        product.setSlug(slug);
        product.setDescription(requestDto.getDescription().trim());
        product.setAvailableColors(cleanOptionalText(requestDto.getAvailableColors()));
        product.setAvailableSizes(cleanOptionalText(requestDto.getAvailableSizes()));
        product.setBestFor(cleanOptionalText(requestDto.getBestFor()));
        product.setImageUrl(cleanOptionalText(requestDto.getImageUrl()));
        product.setActive(requestDto.isActive());

        Product savedProduct = productRepository.save(product);

        return mapToResponseDto(savedProduct);
    }

    public ProductResponseDto updateProductStatusForAdmin(Long productId, boolean active) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        product.setActive(active);

        Product savedProduct = productRepository.save(product);

        return mapToResponseDto(savedProduct);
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

    private String normalizeSlug(String slug) {
        return slug.trim().toLowerCase();
    }

    private String cleanOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
