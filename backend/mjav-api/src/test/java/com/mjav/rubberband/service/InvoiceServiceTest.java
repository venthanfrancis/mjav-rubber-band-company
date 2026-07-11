package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.InvoiceRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    private InvoiceService invoiceService;

    @BeforeEach
    void setUp() {
        invoiceService = new InvoiceService(
                invoiceRepository,
                userRepository,
                customerRepository);
    }

    @Test
    void getCurrentCustomerInvoicesReturnsOnlyLoggedInCustomerInvoices() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        LocalDate invoiceDate = LocalDate.of(2026, 7, 11);
        LocalDate dueDate = LocalDate.of(2026, 8, 10);
        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 11, 13, 45);

        Invoice invoice = new Invoice(
                25L,
                200L,
                "INV-2026-001",
                new BigDecimal("1250.00"),
                "CAD",
                InvoiceStatus.ISSUED,
                invoiceDate,
                dueDate,
                "Payment due in 30 days.");

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(invoice, "id", 300L);
        ReflectionTestUtils.setField(invoice, "createdAt", createdAt);

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(invoiceRepository.findByCustomerIdOrderByCreatedAtDesc(25L))
                .thenReturn(List.of(invoice));

        List<InvoiceResponseDto> invoices =
                invoiceService.getCurrentCustomerInvoices("raj@maplepackaging.ca");

        assertEquals(1, invoices.size());

        InvoiceResponseDto response = invoices.get(0);

        assertEquals(300L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals(200L, response.getOrderId());
        assertEquals("INV-2026-001", response.getInvoiceNumber());
        assertEquals(new BigDecimal("1250.00"), response.getTotalAmount());
        assertEquals("CAD", response.getCurrency());
        assertEquals(InvoiceStatus.ISSUED, response.getStatus());
        assertEquals(invoiceDate, response.getInvoiceDate());
        assertEquals(dueDate, response.getDueDate());
        assertEquals("Payment due in 30 days.", response.getNotes());
        assertEquals(createdAt, response.getCreatedAt());

        verify(invoiceRepository).findByCustomerIdOrderByCreatedAtDesc(25L);
    }
}
