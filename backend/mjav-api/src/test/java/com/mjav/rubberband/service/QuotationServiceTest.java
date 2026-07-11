package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateQuotationRequestDto;
import com.mjav.rubberband.dto.QuotationResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Quotation;
import com.mjav.rubberband.entity.QuotationStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.QuotationRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuotationServiceTest {

    @Mock
    private QuotationRepository quotationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    private QuotationService quotationService;

    @BeforeEach
    void setUp() {
        quotationService = new QuotationService(
                quotationRepository,
                userRepository,
                customerRepository);
    }

    @Test
    void getCurrentCustomerQuotationsReturnsOnlyLoggedInCustomerQuotations() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        Quotation quotation = new Quotation(
                25L,
                10L,
                "QT-2026-001",
                "Natural Rubber Band - 3 tons",
                new BigDecimal("1250.00"),
                "CAD",
                QuotationStatus.SENT,
                "Valid for 15 days.");

        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 11, 11, 15);

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(quotation, "id", 100L);
        ReflectionTestUtils.setField(quotation, "createdAt", createdAt);

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(quotationRepository.findByCustomerIdOrderByCreatedAtDesc(25L))
                .thenReturn(List.of(quotation));

        List<QuotationResponseDto> quotations =
                quotationService.getCurrentCustomerQuotations("raj@maplepackaging.ca");

        assertEquals(1, quotations.size());

        QuotationResponseDto response = quotations.get(0);

        assertEquals(100L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals(10L, response.getEnquiryId());
        assertEquals("QT-2026-001", response.getQuotationNumber());
        assertEquals("Natural Rubber Band - 3 tons", response.getProductsQuoted());
        assertEquals(new BigDecimal("1250.00"), response.getTotalAmount());
        assertEquals("CAD", response.getCurrency());
        assertEquals(QuotationStatus.SENT, response.getStatus());
        assertEquals("Valid for 15 days.", response.getNotes());
        assertEquals(createdAt, response.getCreatedAt());

        verify(quotationRepository).findByCustomerIdOrderByCreatedAtDesc(25L);
    }

    @Test
    void createQuotationForAdminSavesQuotationForCustomer() {
        Customer customer = new Customer(
                new User("Raj Kumar", "raj@maplepackaging.ca", "encoded-password", UserRole.CUSTOMER),
                "Maple Packaging Ltd",
                "Wholesaler");

        CreateQuotationRequestDto requestDto = new CreateQuotationRequestDto();

        ReflectionTestUtils.setField(requestDto, "customerId", 25L);
        ReflectionTestUtils.setField(requestDto, "enquiryId", 10L);
        ReflectionTestUtils.setField(requestDto, "quotationNumber", "QT-2026-002");
        ReflectionTestUtils.setField(requestDto, "productsQuoted", "Natural Rubber Band - 5 tons");
        ReflectionTestUtils.setField(requestDto, "totalAmount", new BigDecimal("2100.00"));
        ReflectionTestUtils.setField(requestDto, "currency", "CAD");
        ReflectionTestUtils.setField(requestDto, "status", QuotationStatus.SENT);
        ReflectionTestUtils.setField(requestDto, "notes", "Valid for 15 days.");

        when(customerRepository.findById(25L)).thenReturn(Optional.of(customer));
        when(quotationRepository.save(any(Quotation.class)))
                .thenAnswer(invocation -> {
                    Quotation savedQuotation = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedQuotation, "id", 101L);
                    return savedQuotation;
                });

        QuotationResponseDto response = quotationService.createQuotationForAdmin(requestDto);

        ArgumentCaptor<Quotation> quotationCaptor = ArgumentCaptor.forClass(Quotation.class);
        verify(quotationRepository).save(quotationCaptor.capture());

        Quotation savedQuotation = quotationCaptor.getValue();

        assertEquals(25L, savedQuotation.getCustomerId());
        assertEquals(10L, savedQuotation.getEnquiryId());
        assertEquals("QT-2026-002", savedQuotation.getQuotationNumber());
        assertEquals("Natural Rubber Band - 5 tons", savedQuotation.getProductsQuoted());
        assertEquals(new BigDecimal("2100.00"), savedQuotation.getTotalAmount());
        assertEquals("CAD", savedQuotation.getCurrency());
        assertEquals(QuotationStatus.SENT, savedQuotation.getStatus());
        assertEquals("Valid for 15 days.", savedQuotation.getNotes());

        assertEquals(101L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals("QT-2026-002", response.getQuotationNumber());
    }
}
