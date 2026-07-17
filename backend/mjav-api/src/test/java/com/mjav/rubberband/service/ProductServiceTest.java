package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.ProductRequestDto;
import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void getActiveProductsReturnsMappedProductResponseList() {
        Product product = new Product(
                "Natural Rubber Band",
                "natural-rubber-band",
                "Bulk natural rubber bands for wholesale packaging buyers.");

        ReflectionTestUtils.setField(product, "id", 1L);
        ReflectionTestUtils.setField(product, "availableColors", "Natural, Amber");
        ReflectionTestUtils.setField(product, "availableSizes", "Medium, Large, Custom bulk sizes");
        ReflectionTestUtils.setField(product, "bestFor", "Wholesale packaging, bundling, distribution");
        ReflectionTestUtils.setField(product, "imageUrl", "/assets/images/products/natural-rubber-band.jpg");

        when(productRepository.findByActiveTrue()).thenReturn(List.of(product));

        List<ProductResponseDto> products = productService.getActiveProducts();

        assertEquals(1, products.size());

        ProductResponseDto response = products.get(0);

        assertEquals(1L, response.getId());
        assertEquals("Natural Rubber Band", response.getProductName());
        assertEquals("natural-rubber-band", response.getSlug());
        assertEquals("Bulk natural rubber bands for wholesale packaging buyers.", response.getDescription());
        assertEquals("Natural, Amber", response.getAvailableColors());
        assertEquals("Medium, Large, Custom bulk sizes", response.getAvailableSizes());
        assertEquals("Wholesale packaging, bundling, distribution", response.getBestFor());
        assertEquals("/assets/images/products/natural-rubber-band.jpg", response.getImageUrl());
        assertTrue(response.isActive());
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchActiveProductsReturnsFilteredProductResponseList() {
        Product product = new Product(
                "Red Rubber Band",
                "red-rubber-band",
                "Red rubber bands for color-coded bundling.",
                "Red",
                "Medium, Large",
                "Color coding, packaging operations",
                "/assets/images/rubber-bands-hero.png");

        ReflectionTestUtils.setField(product, "id", 2L);

        when(productRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(product));

        List<ProductResponseDto> products = productService.searchActiveProducts(
                "red",
                "Red",
                "Large",
                "nameAsc");

        assertEquals(1, products.size());
        assertEquals("Red Rubber Band", products.get(0).getProductName());
        assertEquals("red-rubber-band", products.get(0).getSlug());

        verify(productRepository).findAll(any(Specification.class), any(Sort.class));
    }

    @Test
    void createProductForAdminSavesProductWithNormalizedSlug() {
        ProductRequestDto requestDto = new ProductRequestDto();

        ReflectionTestUtils.setField(requestDto, "productName", "Blue Rubber Band");
        ReflectionTestUtils.setField(requestDto, "slug", " Blue-Rubber-Band ");
        ReflectionTestUtils.setField(requestDto, "description", "Bulk blue rubber bands for packaging.");
        ReflectionTestUtils.setField(requestDto, "availableColors", "Blue");
        ReflectionTestUtils.setField(requestDto, "availableSizes", "Large");
        ReflectionTestUtils.setField(requestDto, "bestFor", "Wholesale packaging");
        ReflectionTestUtils.setField(requestDto, "imageUrl", "/assets/images/products/blue.jpg");
        ReflectionTestUtils.setField(requestDto, "active", true);

        when(productRepository.existsBySlug("blue-rubber-band")).thenReturn(false);
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product savedProduct = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedProduct, "id", 10L);
                    return savedProduct;
                });

        ProductResponseDto response = productService.createProductForAdmin(requestDto);

        assertEquals(10L, response.getId());
        assertEquals("Blue Rubber Band", response.getProductName());
        assertEquals("blue-rubber-band", response.getSlug());
        assertTrue(response.isActive());

        verify(productRepository).save(argThat(product ->
                product.getSlug().equals("blue-rubber-band")
                        && product.getAvailableColors().equals("Blue")));
    }

    @Test
    void updateProductStatusForAdminChangesActiveFlag() {
        Product product = new Product(
                "Natural Rubber Band",
                "natural-rubber-band",
                "Bulk natural rubber bands for wholesale packaging buyers.");

        ReflectionTestUtils.setField(product, "id", 1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        ProductResponseDto response = productService.updateProductStatusForAdmin(1L, false);

        assertEquals(1L, response.getId());
        assertEquals(false, response.isActive());

        verify(productRepository).save(product);
    }
}
