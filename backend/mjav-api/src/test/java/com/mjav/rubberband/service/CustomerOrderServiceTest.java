package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.OrderResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.OrderStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerOrderRepository;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerOrderServiceTest {

    @Mock
    private CustomerOrderRepository customerOrderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    private CustomerOrderService customerOrderService;

    @BeforeEach
    void setUp() {
        customerOrderService = new CustomerOrderService(
                customerOrderRepository,
                userRepository,
                customerRepository);
    }

    @Test
    void getCurrentCustomerOrdersReturnsOnlyLoggedInCustomerOrders() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        CustomerOrder order = new CustomerOrder(
                25L,
                100L,
                "ORD-2026-001",
                "Natural Rubber Band - 3 tons",
                new BigDecimal("1250.00"),
                "CAD",
                OrderStatus.CONFIRMED,
                "Deliver to Toronto warehouse.");

        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 11, 12, 20);

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(order, "id", 200L);
        ReflectionTestUtils.setField(order, "createdAt", createdAt);

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(customerOrderRepository.findByCustomerIdOrderByCreatedAtDesc(25L))
                .thenReturn(List.of(order));

        List<OrderResponseDto> orders =
                customerOrderService.getCurrentCustomerOrders("raj@maplepackaging.ca");

        assertEquals(1, orders.size());

        OrderResponseDto response = orders.get(0);

        assertEquals(200L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals(100L, response.getQuotationId());
        assertEquals("ORD-2026-001", response.getOrderNumber());
        assertEquals("Natural Rubber Band - 3 tons", response.getProductsOrdered());
        assertEquals(new BigDecimal("1250.00"), response.getTotalAmount());
        assertEquals("CAD", response.getCurrency());
        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        assertEquals("Deliver to Toronto warehouse.", response.getDeliveryNotes());
        assertEquals(createdAt, response.getCreatedAt());

        verify(customerOrderRepository).findByCustomerIdOrderByCreatedAtDesc(25L);
    }
}
