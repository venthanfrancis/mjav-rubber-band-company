package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
