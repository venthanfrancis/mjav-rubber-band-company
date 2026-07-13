package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateInvoiceRequestDto;
import com.mjav.rubberband.dto.CreateInvoiceLineItemDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.Invoice;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.InvoiceRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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

    @Mock
    private CustomerOrderRepository customerOrderRepository;

    private InvoiceService invoiceService;

    @BeforeEach
    void setUp() {
        invoiceService = new InvoiceService(
                invoiceRepository,
                userRepository,
                customerRepository,
                customerOrderRepository);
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

        Invoice firstInvoice = new Invoice(
                25L,
                200L,
                "INV-2026-001",
                new BigDecimal("1250.00"),
                "CAD",
                InvoiceStatus.ISSUED,
                invoiceDate,
                dueDate,
                "Payment due in 30 days.");

        Invoice secondInvoice = new Invoice(
                25L,
                201L,
                "INV-2026-002",
                new BigDecimal("950.00"),
                "CAD",
                InvoiceStatus.ISSUED,
                invoiceDate.plusDays(1),
                dueDate.plusDays(1),
                "Second customer invoice.");

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(firstInvoice, "id", 300L);
        ReflectionTestUtils.setField(firstInvoice, "createdAt", createdAt);
        ReflectionTestUtils.setField(secondInvoice, "id", 301L);
        ReflectionTestUtils.setField(secondInvoice, "createdAt", createdAt.minusDays(1));

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(invoiceRepository.findByCustomerIdOrderByCreatedAtDesc(25L))
                .thenReturn(List.of(firstInvoice, secondInvoice));

        List<InvoiceResponseDto> invoices =
                invoiceService.getCurrentCustomerInvoices("raj@maplepackaging.ca");

        assertEquals(2, invoices.size());
        assertTrue(invoices.stream()
                .allMatch(invoice -> invoice.getCustomerId().equals(25L)));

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
        verify(invoiceRepository, never()).findAll();
    }

    @Test
    void createInvoiceForAdminSavesInvoiceFromOrder() {
        Customer customer = new Customer(
                new User("Raj Kumar", "raj@maplepackaging.ca", "encoded-password", UserRole.CUSTOMER),
                "Maple Packaging Ltd",
                "Wholesaler");

        CustomerOrder order = new CustomerOrder(
                25L,
                101L,
                "ORD-2026-002",
                "Natural Rubber Band - 5 tons",
                new BigDecimal("2100.00"),
                "CAD",
                OrderStatus.CONFIRMED,
                "Deliver to Toronto warehouse.");

        LocalDate invoiceDate = LocalDate.of(2026, 7, 11);
        LocalDate dueDate = LocalDate.of(2026, 8, 10);

        CreateInvoiceRequestDto requestDto = new CreateInvoiceRequestDto();

        ReflectionTestUtils.setField(requestDto, "customerId", 25L);
        ReflectionTestUtils.setField(requestDto, "orderId", 201L);
        ReflectionTestUtils.setField(requestDto, "invoiceNumber", "INV-2026-002");
        ReflectionTestUtils.setField(requestDto, "totalAmount", new BigDecimal("2100.00"));
        ReflectionTestUtils.setField(requestDto, "currency", "CAD");
        ReflectionTestUtils.setField(requestDto, "status", InvoiceStatus.ISSUED);
        ReflectionTestUtils.setField(requestDto, "invoiceDate", invoiceDate);
        ReflectionTestUtils.setField(requestDto, "dueDate", dueDate);
        ReflectionTestUtils.setField(requestDto, "notes", "Payment due in 30 days.");
        ReflectionTestUtils.setField(requestDto, "lineItems", List.of(createLineItemDto()));

        when(customerRepository.findById(25L)).thenReturn(Optional.of(customer));
        when(customerOrderRepository.findById(201L)).thenReturn(Optional.of(order));
        when(invoiceRepository.save(any(Invoice.class)))
                .thenAnswer(invocation -> {
                    Invoice savedInvoice = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedInvoice, "id", 301L);
                    return savedInvoice;
                });

        InvoiceResponseDto response = invoiceService.createInvoiceForAdmin(requestDto);

        ArgumentCaptor<Invoice> invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).save(invoiceCaptor.capture());

        Invoice savedInvoice = invoiceCaptor.getValue();

        assertEquals(25L, savedInvoice.getCustomerId());
        assertEquals(201L, savedInvoice.getOrderId());
        assertEquals("INV-2026-002", savedInvoice.getInvoiceNumber());
        assertEquals(new BigDecimal("2100.00"), savedInvoice.getTotalAmount());
        assertEquals("CAD", savedInvoice.getCurrency());
        assertEquals(InvoiceStatus.ISSUED, savedInvoice.getStatus());
        assertEquals(invoiceDate, savedInvoice.getInvoiceDate());
        assertEquals(dueDate, savedInvoice.getDueDate());
        assertEquals("Payment due in 30 days.", savedInvoice.getNotes());
        assertEquals(1, savedInvoice.getLineItems().size());
        assertEquals("Natural Rubber Band", savedInvoice.getLineItems().get(0).getProductName());
        assertEquals(new BigDecimal("350.00"), savedInvoice.getLineItems().get(0).getUnitPrice());
        assertEquals(new BigDecimal("2100.00"), savedInvoice.getLineItems().get(0).getLineTotal());

        assertEquals(301L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals(201L, response.getOrderId());
        assertEquals("INV-2026-002", response.getInvoiceNumber());
        assertEquals(1, response.getLineItems().size());
        assertEquals("Natural Rubber Band", response.getLineItems().get(0).getProductName());
    }

    @Test
    void getInvoiceByIdForCurrentCustomerRejectsOtherCustomerInvoice() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        Invoice invoice = new Invoice(
                99L,
                201L,
                "INV-2026-009",
                new BigDecimal("2100.00"),
                "CAD",
                InvoiceStatus.ISSUED,
                LocalDate.of(2026, 7, 11),
                LocalDate.of(2026, 8, 10),
                "Different customer invoice.");

        ReflectionTestUtils.setField(customer, "id", 25L);

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(invoiceRepository.findById(300L)).thenReturn(Optional.of(invoice));

        assertThrows(
                NotFoundException.class,
                () -> invoiceService.getInvoiceByIdForCurrentCustomer(300L, "raj@maplepackaging.ca"));
    }

    private CreateInvoiceLineItemDto createLineItemDto() {
        CreateInvoiceLineItemDto lineItemDto = new CreateInvoiceLineItemDto();

        ReflectionTestUtils.setField(lineItemDto, "productName", "Natural Rubber Band");
        ReflectionTestUtils.setField(lineItemDto, "color", "Natural");
        ReflectionTestUtils.setField(lineItemDto, "size", "Large");
        ReflectionTestUtils.setField(lineItemDto, "quantity", "5 tons");
        ReflectionTestUtils.setField(lineItemDto, "unitPrice", new BigDecimal("350.00"));
        ReflectionTestUtils.setField(lineItemDto, "lineTotal", new BigDecimal("2100.00"));

        return lineItemDto;
    }
}
