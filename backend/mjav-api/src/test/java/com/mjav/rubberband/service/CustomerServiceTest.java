package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private UserRepository userRepository;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerRepository, userRepository);
    }

    @Test
    void getCurrentCustomerProfileReturnsProfileForLoggedInUserOnly() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));

        CustomerResponseDto response =
                customerService.getCurrentCustomerProfile("raj@maplepackaging.ca");

        assertEquals(25L, response.getId());
        assertEquals(15L, response.getUserId());
        assertEquals("Raj Kumar", response.getContactName());
        assertEquals("raj@maplepackaging.ca", response.getEmail());
        assertEquals("Maple Packaging Ltd", response.getCompanyName());

        verify(userRepository).findByEmail("raj@maplepackaging.ca");
        verify(customerRepository).findByUser(user);
        verify(customerRepository, never()).findAll();
    }

    @Test
    void getCurrentCustomerProfileThrowsWhenUserDoesNotExist() {
        when(userRepository.findByEmail("missing@mjav.ca")).thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> customerService.getCurrentCustomerProfile("missing@mjav.ca"));

        verify(customerRepository, never()).findAll();
    }

    @Test
    void convertToResponseDtoMapsCustomerAndUserData() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 11, 10, 30);

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(customer, "phone", "416-555-0199");
        ReflectionTestUtils.setField(customer, "addressLine1", "100 King Street West");
        ReflectionTestUtils.setField(customer, "city", "Toronto");
        ReflectionTestUtils.setField(customer, "province", "Ontario");
        ReflectionTestUtils.setField(customer, "postalCode", "M5X 1A9");
        ReflectionTestUtils.setField(customer, "country", "Canada");
        ReflectionTestUtils.setField(customer, "createdAt", createdAt);

        CustomerResponseDto response = customerService.convertToResponseDto(customer);

        assertEquals(25L, response.getId());
        assertEquals(15L, response.getUserId());
        assertEquals("Raj Kumar", response.getContactName());
        assertEquals("raj@maplepackaging.ca", response.getEmail());
        assertEquals("Maple Packaging Ltd", response.getCompanyName());
        assertEquals("Wholesaler", response.getCompanyType());
        assertEquals("416-555-0199", response.getPhone());
        assertEquals("100 King Street West", response.getAddressLine1());
        assertEquals("Toronto", response.getCity());
        assertEquals("Ontario", response.getProvince());
        assertEquals("M5X 1A9", response.getPostalCode());
        assertEquals("Canada", response.getCountry());
        assertTrue(response.isActive());
        assertEquals(createdAt, response.getCreatedAt());
    }
}
