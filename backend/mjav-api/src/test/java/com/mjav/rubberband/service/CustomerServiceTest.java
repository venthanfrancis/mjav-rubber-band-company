package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.UpdateCustomerRequestDto;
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

    @Test
    void updateCustomerForAdminUpdatesCompanyProfileFields() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        UpdateCustomerRequestDto requestDto = new UpdateCustomerRequestDto();

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(requestDto, "companyName", " Maple Distribution Ltd ");
        ReflectionTestUtils.setField(requestDto, "companyType", " Distributor ");
        ReflectionTestUtils.setField(requestDto, "phone", " 416-555-0101 ");
        ReflectionTestUtils.setField(requestDto, "addressLine1", " 200 Supply Road ");
        ReflectionTestUtils.setField(requestDto, "city", " Toronto ");
        ReflectionTestUtils.setField(requestDto, "province", " ON ");
        ReflectionTestUtils.setField(requestDto, "postalCode", " M5V 1A1 ");
        ReflectionTestUtils.setField(requestDto, "country", " Canada ");

        when(customerRepository.findById(25L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);

        AdminCustomerResponseDto response = customerService.updateCustomerForAdmin(25L, requestDto);

        assertEquals(25L, response.getCustomerId());
        assertEquals("Maple Distribution Ltd", response.getCompanyName());
        assertEquals("Distributor", response.getCompanyType());
        assertEquals("416-555-0101", response.getPhone());
        assertEquals("Raj Kumar", response.getContactPerson());

        verify(customerRepository).save(customer);
    }

    @Test
    void updateCurrentCustomerProfileUpdatesLoggedInCustomerOnly() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        UpdateCustomerRequestDto requestDto = new UpdateCustomerRequestDto();

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        ReflectionTestUtils.setField(requestDto, "companyName", " Maple Distribution Ltd ");
        ReflectionTestUtils.setField(requestDto, "companyType", " Distributor ");
        ReflectionTestUtils.setField(requestDto, "phone", " 416-555-0101 ");
        ReflectionTestUtils.setField(requestDto, "addressLine1", " 200 Supply Road ");
        ReflectionTestUtils.setField(requestDto, "addressLine2", " Unit 4 ");
        ReflectionTestUtils.setField(requestDto, "city", " Toronto ");
        ReflectionTestUtils.setField(requestDto, "province", " ON ");
        ReflectionTestUtils.setField(requestDto, "postalCode", " M5V 1A1 ");
        ReflectionTestUtils.setField(requestDto, "country", " Canada ");

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);

        CustomerResponseDto response = customerService.updateCurrentCustomerProfile(
                "raj@maplepackaging.ca",
                requestDto);

        assertEquals(25L, response.getId());
        assertEquals("Maple Distribution Ltd", response.getCompanyName());
        assertEquals("Distributor", response.getCompanyType());
        assertEquals("416-555-0101", response.getPhone());
        assertEquals("200 Supply Road", response.getAddressLine1());
        assertEquals("Unit 4", response.getAddressLine2());
        assertEquals("Toronto", response.getCity());
        assertEquals("ON", response.getProvince());
        assertEquals("M5V 1A1", response.getPostalCode());
        assertEquals("Canada", response.getCountry());

        verify(customerRepository).findByUser(user);
        verify(customerRepository).save(customer);
        verify(customerRepository, never()).findById(25L);
    }

    @Test
    void updateCustomerStatusForAdminChangesActiveFlag() {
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

        when(customerRepository.findById(25L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);

        AdminCustomerResponseDto response = customerService.updateCustomerStatusForAdmin(25L, false);

        assertEquals(25L, response.getCustomerId());
        assertEquals(false, response.isActive());

        verify(customerRepository).save(customer);
    }
}
