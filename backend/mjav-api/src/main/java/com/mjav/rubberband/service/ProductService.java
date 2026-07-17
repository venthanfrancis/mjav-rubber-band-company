package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.ProductRequestDto;
import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import java.util.List;
import java.util.Locale;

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

    public List<ProductResponseDto> searchActiveProducts(
            String search,
            String color,
            String size,
            String sort) {
        return productRepository.findAll(buildActiveProductSpecification(search, color, size), buildProductSort(sort))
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

    private Specification<Product> buildActiveProductSpecification(
            String search,
            String color,
            String size) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.isTrue(root.get("active"));

            if (!isBlank(search)) {
                String searchPattern = toLikePattern(search);
                Predicate nameMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("productName")),
                        searchPattern);
                Predicate descriptionMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")),
                        searchPattern);
                Predicate bestForMatch = criteriaBuilder.like(
                        lowerNullable(criteriaBuilder, root.get("bestFor")),
                        searchPattern);

                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.or(nameMatch, descriptionMatch, bestForMatch));
            }

            if (!isBlank(color)) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.like(
                                lowerNullable(criteriaBuilder, root.get("availableColors")),
                                toLikePattern(color)));
            }

            if (!isBlank(size)) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.like(
                                lowerNullable(criteriaBuilder, root.get("availableSizes")),
                                toLikePattern(size)));
            }

            return predicate;
        };
    }

    private Expression<String> lowerNullable(
            jakarta.persistence.criteria.CriteriaBuilder criteriaBuilder,
            Expression<String> expression) {
        return criteriaBuilder.lower(criteriaBuilder.coalesce(expression, ""));
    }

    private Sort buildProductSort(String sort) {
        if ("nameDesc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "productName");
        }

        if ("newest".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }

        if ("nameAsc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.ASC, "productName");
        }

        return Sort.by(Sort.Direction.ASC, "id");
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

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String toLikePattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
