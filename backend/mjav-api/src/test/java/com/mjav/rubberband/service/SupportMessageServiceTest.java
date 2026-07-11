package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.SupportMessageResponseDto;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
