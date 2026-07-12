package com.mjav.rubberband.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestDtoValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void createQuotationRequiresPositiveCustomerId() {
        CreateQuotationRequestDto requestDto = new CreateQuotationRequestDto();
        ReflectionTestUtils.setField(requestDto, "customerId", 0L);

        Set<ConstraintViolation<CreateQuotationRequestDto>> violations =
                validator.validateProperty(requestDto, "customerId");

        assertTrue(hasMessage(violations, "Customer id must be greater than 0"));
    }

    @Test
    void createOrderRequiresPositiveQuotationId() {
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        ReflectionTestUtils.setField(requestDto, "quotationId", -1L);

        Set<ConstraintViolation<CreateOrderRequestDto>> violations =
                validator.validateProperty(requestDto, "quotationId");

        assertTrue(hasMessage(violations, "Quotation id must be greater than 0"));
    }

    @Test
    void createInvoiceRequiresPositiveOrderId() {
        CreateInvoiceRequestDto requestDto = new CreateInvoiceRequestDto();
        ReflectionTestUtils.setField(requestDto, "orderId", 0L);

        Set<ConstraintViolation<CreateInvoiceRequestDto>> violations =
                validator.validateProperty(requestDto, "orderId");

        assertTrue(hasMessage(violations, "Order id must be greater than 0"));
    }

    @Test
    void createUserRejectsOverlyLongEmail() {
        CreateUserRequestDto requestDto = new CreateUserRequestDto();
        ReflectionTestUtils.setField(requestDto, "email", "a".repeat(153) + "@mjav.ca");

        Set<ConstraintViolation<CreateUserRequestDto>> violations =
                validator.validateProperty(requestDto, "email");

        assertTrue(hasMessage(violations, "Email must be 160 characters or less"));
    }

    private boolean hasMessage(Set<? extends ConstraintViolation<?>> violations, String message) {
        return violations.stream()
                .anyMatch((violation) -> message.equals(violation.getMessage()));
    }
}
