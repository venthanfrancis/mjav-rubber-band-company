package com.mjav.rubberband.exception;

import com.mjav.rubberband.controller.EnquiryController;
import com.mjav.rubberband.service.EnquiryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.mjav.rubberband.dto.ApiErrorResponseDto;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private EnquiryService enquiryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new EnquiryController(enquiryService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createEnquiryReturnsValidationErrorsWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/api/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.fullName").value("Full name is required"))
                .andExpect(jsonPath("$.errors.companyName").value("Company name is required"))
                .andExpect(jsonPath("$.errors.emailAddress").value("Email address is required"))
                .andExpect(jsonPath("$.errors.phoneNumber").value("Phone number is required"))
                .andExpect(jsonPath("$.errors.companyType").value("Company type is required"))
                .andExpect(jsonPath("$.errors.productsRequired").value("Products required is required"));
    }

    @Test
    void createEnquiryReturnsErrorWhenRequestBodyIsInvalid() throws Exception {
        mockMvc.perform(post("/api/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"))
                .andExpect(jsonPath("$.errors.request")
                        .value("Request body is missing or contains invalid values"));
    }

    @Test
    void createEnquiryReturnsErrorWhenServiceThrowsRuntimeException() throws Exception {
        when(enquiryService.createEnquiry(any()))
                .thenThrow(new BadRequestException("A user already exists with this email address"));

        String requestBody = """
                {
                  "fullName": "Test Buyer",
                  "companyName": "ABC Wholesale Ltd",
                  "emailAddress": "buyer@abcwholesale.ca",
                  "phoneNumber": "4165550101",
                  "companyType": "Wholesaler",
                  "productsRequired": "Natural Rubber Band - 2 tons",
                  "message": "Please send wholesale pricing."
                }
                """;

        mockMvc.perform(post("/api/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("A user already exists with this email address"))
                .andExpect(jsonPath("$.errors.request")
                        .value("A user already exists with this email address"));
    }

    @Test
    void createEnquiryReturnsSafeErrorWhenUnexpectedExceptionHappens() throws Exception {
        when(enquiryService.createEnquiry(any()))
                .thenThrow(new RuntimeException("Internal database connection failed"));

        String requestBody = """
                {
                  "fullName": "Test Buyer",
                  "companyName": "ABC Wholesale Ltd",
                  "emailAddress": "buyer@abcwholesale.ca",
                  "phoneNumber": "4165550101",
                  "companyType": "Wholesaler",
                  "productsRequired": "Natural Rubber Band - 2 tons",
                  "message": "Please send wholesale pricing."
                }
                """;

        mockMvc.perform(post("/api/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Unexpected server error"))
                .andExpect(jsonPath("$.errors.request")
                        .value("Something went wrong. Please contact support if the problem continues."));
    }

    @Test
    void handleNotFoundExceptionReturnsNotFoundStatus() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<ApiErrorResponseDto> response =
                handler.handleNotFoundException(new NotFoundException("Product not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Product not found", response.getBody().getMessage());
        assertEquals("Product not found", response.getBody().getErrors().get("request"));
    }

    @Test
    void handleUnauthorizedExceptionReturnsUnauthorizedStatus() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<ApiErrorResponseDto> response =
                handler.handleUnauthorizedException(new UnauthorizedException("Invalid email or password"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid email or password", response.getBody().getMessage());
        assertEquals("Invalid email or password", response.getBody().getErrors().get("request"));
    }
}
