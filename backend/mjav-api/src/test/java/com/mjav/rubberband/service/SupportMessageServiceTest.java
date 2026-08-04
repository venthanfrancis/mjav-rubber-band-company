package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminSupportMessageRequestDto;
import com.mjav.rubberband.dto.SupportMessageResponseDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.entity.InvoiceStatus;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.SupportMessage;
import com.mjav.rubberband.entity.SupportMessageStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.SupportMessageRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupportMessageServiceTest {

    @Mock
    private SupportMessageRepository supportMessageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    private SupportMessageService supportMessageService;

    @BeforeEach
    void setUp() {
        supportMessageService = new SupportMessageService(
                supportMessageRepository,
                userRepository,
                customerRepository);
    }

    @Test
    void getCurrentCustomerMessagesReturnsOnlyLoggedInCustomerMessages() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        SupportMessage supportMessage = new SupportMessage(
                25L,
                "Delivery question",
                "Can you confirm the delivery schedule?");

        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 11, 14, 30);

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(supportMessage, "id", 400L);
        ReflectionTestUtils.setField(supportMessage, "createdAt", createdAt);

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(supportMessageRepository.findByCustomerIdOrderByCreatedAtDesc(25L))
                .thenReturn(List.of(supportMessage));

        List<SupportMessageResponseDto> messages =
                supportMessageService.getCurrentCustomerMessages("raj@maplepackaging.ca");

        assertEquals(1, messages.size());

        SupportMessageResponseDto response = messages.get(0);

        assertEquals(400L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals("Delivery question", response.getSubject());
        assertEquals("Can you confirm the delivery schedule?", response.getMessage());
        assertEquals(SupportMessageStatus.OPEN, response.getStatus());
        assertEquals(createdAt, response.getCreatedAt());

        verify(supportMessageRepository).findByCustomerIdOrderByCreatedAtDesc(25L);
    }

    @Test
    void createInvoiceReminderForAdminCreatesCustomerVisibleMessage() {
        InvoiceResponseDto invoice = new InvoiceResponseDto(
                300L,
                25L,
                201L,
                "INV-2026-002",
                new BigDecimal("2100.00"),
                "INR",
                InvoiceStatus.ISSUED,
                LocalDate.of(2026, 7, 11),
                LocalDate.of(2026, 8, 10),
                "Payment due in 30 days.",
                List.of(),
                LocalDateTime.of(2026, 7, 11, 13, 45));

        when(supportMessageRepository.save(any(SupportMessage.class)))
                .thenAnswer(invocation -> {
                    SupportMessage savedMessage = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedMessage, "id", 401L);
                    return savedMessage;
                });

        SupportMessageResponseDto response = supportMessageService.createInvoiceReminderForAdmin(invoice);

        assertEquals(401L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals("Payment reminder for INV-2026-002", response.getSubject());
        assertEquals(SupportMessageStatus.OPEN, response.getStatus());

        verify(supportMessageRepository).save(argThat(message ->
                message.getCustomerId().equals(25L)
                        && message.getSubject().equals("Payment reminder for INV-2026-002")
                        && message.getMessage().contains("INR 2100.00")
                        && message.getMessage().contains("2026-08-10")));
    }

    @Test
    void createMessageForAdminCreatesCustomerVisibleMessage() {
        Customer customer = new Customer(
                new User("Raj Kumar", "raj@maplepackaging.ca", "encoded-password", UserRole.CUSTOMER),
                "Maple Packaging Ltd",
                "Wholesaler");

        AdminSupportMessageRequestDto requestDto = new AdminSupportMessageRequestDto();

        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(requestDto, "customerId", 25L);
        ReflectionTestUtils.setField(requestDto, "subject", "Order update");
        ReflectionTestUtils.setField(requestDto, "message", "Your bulk order is being prepared for dispatch.");

        when(customerRepository.findById(25L)).thenReturn(Optional.of(customer));
        when(supportMessageRepository.save(any(SupportMessage.class)))
                .thenAnswer(invocation -> {
                    SupportMessage savedMessage = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedMessage, "id", 402L);
                    return savedMessage;
                });

        SupportMessageResponseDto response = supportMessageService.createMessageForAdmin(requestDto);

        assertEquals(402L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals("Order update", response.getSubject());
        assertEquals("Your bulk order is being prepared for dispatch.", response.getMessage());
        assertEquals(SupportMessageStatus.OPEN, response.getStatus());

        verify(supportMessageRepository).save(argThat(message ->
                message.getCustomerId().equals(25L)
                        && message.getSubject().equals("Order update")
                        && message.getMessage().equals("Your bulk order is being prepared for dispatch.")));
    }

    @Test
    void getAllMessagesForAdminReturnsAllMessagesNewestFirst() {
        SupportMessage supportMessage = new SupportMessage(
                25L,
                "Invoice question",
                "Can you confirm payment status?");

        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 12, 10, 30);

        ReflectionTestUtils.setField(supportMessage, "id", 402L);
        ReflectionTestUtils.setField(supportMessage, "createdAt", createdAt);

        when(supportMessageRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(supportMessage));

        List<SupportMessageResponseDto> messages = supportMessageService.getAllMessagesForAdmin();

        assertEquals(1, messages.size());
        assertEquals(402L, messages.get(0).getId());
        assertEquals("Invoice question", messages.get(0).getSubject());

        verify(supportMessageRepository).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void updateMessageStatusForAdminSavesNewStatus() {
        SupportMessage supportMessage = new SupportMessage(
                25L,
                "Delivery question",
                "Can you confirm the delivery schedule?");

        ReflectionTestUtils.setField(supportMessage, "id", 403L);

        when(supportMessageRepository.findById(403L)).thenReturn(Optional.of(supportMessage));
        when(supportMessageRepository.save(supportMessage)).thenReturn(supportMessage);

        SupportMessageResponseDto response = supportMessageService.updateMessageStatusForAdmin(
                403L,
                SupportMessageStatus.RESOLVED);

        assertEquals(403L, response.getId());
        assertEquals(SupportMessageStatus.RESOLVED, response.getStatus());

        verify(supportMessageRepository).save(supportMessage);
    }
}
