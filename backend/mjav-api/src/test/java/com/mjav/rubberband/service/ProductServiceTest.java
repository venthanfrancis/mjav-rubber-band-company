package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.ProductResponseDto;
import com.mjav.rubberband.entity.Product;
import com.mjav.rubberband.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
}
