package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateEnquiryRequestDto;
import com.mjav.rubberband.dto.CustomerEnquiryRequestDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.EnquiryRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnquiryServiceTest {

    @Mock
    private EnquiryRepository enquiryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private EnquiryService enquiryService;

    @BeforeEach
    void setUp() {
        enquiryService = new EnquiryService(
                enquiryRepository,
                userRepository,
                customerRepository,
                customerService,
                passwordEncoder);
    }

    @Test
    void createEnquirySavesPublicEnquiryWithNewStatus() {
        CreateEnquiryRequestDto requestDto = createRequestDto();

        when(enquiryRepository.save(any(Enquiry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EnquiryResponseDto response = enquiryService.createEnquiry(requestDto);

        ArgumentCaptor<Enquiry> enquiryCaptor = ArgumentCaptor.forClass(Enquiry.class);
        verify(enquiryRepository).save(enquiryCaptor.capture());

        Enquiry savedEnquiry = enquiryCaptor.getValue();

        assertEquals("Raj Kumar", savedEnquiry.getFullName());
        assertEquals("Maple Packaging Ltd", savedEnquiry.getCompanyName());
        assertEquals("raj@maplepackaging.ca", savedEnquiry.getEmailAddress());
        assertEquals("416-555-0199", savedEnquiry.getPhoneNumber());
        assertEquals("Wholesaler", savedEnquiry.getCompanyType());
        assertEquals("Natural Rubber Band, Red Rubber Band - 3 tons", savedEnquiry.getProductsRequired());
        assertEquals("Need monthly wholesale supply.", savedEnquiry.getMessage());
        assertEquals(1, savedEnquiry.getProductItems().size());
        assertEquals("Natural Rubber Band", savedEnquiry.getProductItems().get(0).getProductName());
        assertEquals("Natural", savedEnquiry.getProductItems().get(0).getColor());
        assertEquals("Large", savedEnquiry.getProductItems().get(0).getSize());
        assertEquals("3 tons", savedEnquiry.getProductItems().get(0).getQuantity());
        assertEquals(EnquiryStatus.NEW, savedEnquiry.getStatus());

        assertEquals("Raj Kumar", response.getFullName());
        assertEquals("Maple Packaging Ltd", response.getCompanyName());
        assertEquals("raj@maplepackaging.ca", response.getEmailAddress());
        assertEquals("416-555-0199", response.getPhoneNumber());
        assertEquals("Wholesaler", response.getCompanyType());
        assertEquals("Natural Rubber Band, Red Rubber Band - 3 tons", response.getProductsRequired());
        assertEquals("Need monthly wholesale supply.", response.getMessage());
        assertEquals(1, response.getProductItems().size());
        assertEquals("Natural Rubber Band", response.getProductItems().get(0).getProductName());
        assertEquals(EnquiryStatus.NEW, response.getStatus());
    }

    @Test
    void createCurrentCustomerEnquiryLinksLoggedInCustomer() {
        User user = new User(
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "encoded-password",
                UserRole.CUSTOMER);

        Customer customer = new Customer(
                user,
                "Maple Packaging Ltd",
                "Wholesaler");

        CustomerEnquiryRequestDto requestDto = new CustomerEnquiryRequestDto();

        ReflectionTestUtils.setField(user, "id", 15L);
        ReflectionTestUtils.setField(customer, "id", 25L);
        customer.setPhone("416-555-0199");
        ReflectionTestUtils.setField(requestDto, "productsRequired", "Natural Rubber Band - 5 tons");
        ReflectionTestUtils.setField(requestDto, "message", "Need repeat monthly supply.");
        ReflectionTestUtils.setField(
                requestDto,
                "productItems",
                java.util.List.of(createProductItemDto()));

        when(userRepository.findByEmail("raj@maplepackaging.ca")).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(enquiryRepository.save(any(Enquiry.class)))
                .thenAnswer(invocation -> {
                    Enquiry savedEnquiry = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedEnquiry, "id", 11L);
                    return savedEnquiry;
                });

        EnquiryResponseDto response = enquiryService.createCurrentCustomerEnquiry(
                "raj@maplepackaging.ca",
                requestDto);

        ArgumentCaptor<Enquiry> enquiryCaptor = ArgumentCaptor.forClass(Enquiry.class);
        verify(enquiryRepository).save(enquiryCaptor.capture());

        Enquiry savedEnquiry = enquiryCaptor.getValue();

        assertEquals(25L, savedEnquiry.getCustomerId());
        assertEquals("Raj Kumar", savedEnquiry.getFullName());
        assertEquals("Maple Packaging Ltd", savedEnquiry.getCompanyName());
        assertEquals("raj@maplepackaging.ca", savedEnquiry.getEmailAddress());
        assertEquals("416-555-0199", savedEnquiry.getPhoneNumber());
        assertEquals("Wholesaler", savedEnquiry.getCompanyType());
        assertEquals("Natural Rubber Band - 5 tons", savedEnquiry.getProductsRequired());
        assertEquals(1, savedEnquiry.getProductItems().size());

        assertEquals(11L, response.getId());
        assertEquals(25L, response.getCustomerId());
        assertEquals(EnquiryStatus.NEW, response.getStatus());
    }

    @Test
    void convertEnquiryToCustomerCreatesUserCustomerAndLinksEnquiry() {
        Enquiry enquiry = new Enquiry(
                "Raj Kumar",
                "Maple Packaging Ltd",
                "raj@maplepackaging.ca",
                "416-555-0199",
                "Wholesaler",
                "Natural Rubber Band - 3 tons",
                "Need monthly wholesale supply.");

        CustomerResponseDto customerResponseDto = new CustomerResponseDto(
                25L,
                15L,
                "Raj Kumar",
                "raj@maplepackaging.ca",
                "Maple Packaging Ltd",
                "Wholesaler",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                null);

        when(enquiryRepository.findById(10L)).thenReturn(Optional.of(enquiry));
        when(userRepository.existsByEmail("raj@maplepackaging.ca")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-temporary-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User savedUser = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedUser, "id", 15L);
                    return savedUser;
                });

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> {
                    Customer savedCustomer = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedCustomer, "id", 25L);
                    return savedCustomer;
                });

        when(customerService.convertToResponseDto(any(Customer.class)))
                .thenReturn(customerResponseDto);

        CustomerResponseDto response = enquiryService.convertEnquiryToCustomer(10L);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals("Raj Kumar", savedUser.getFullName());
        assertEquals("raj@maplepackaging.ca", savedUser.getEmail());
        assertEquals("encoded-temporary-password", savedUser.getPassword());
        assertEquals(UserRole.CUSTOMER, savedUser.getRole());

        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(customerCaptor.capture());

        Customer savedCustomer = customerCaptor.getValue();

        assertEquals(savedUser, savedCustomer.getUser());
        assertEquals("Maple Packaging Ltd", savedCustomer.getCompanyName());
        assertEquals("Wholesaler", savedCustomer.getCompanyType());
        assertEquals(25L, enquiry.getCustomerId());

        verify(enquiryRepository).save(enquiry);

        assertEquals(25L, response.getId());
        assertEquals(15L, response.getUserId());
        assertEquals("Raj Kumar", response.getContactName());
        assertEquals("raj@maplepackaging.ca", response.getEmail());
        assertEquals("Maple Packaging Ltd", response.getCompanyName());
    }

    @Test
    void convertEnquiryToCustomerThrowsExceptionWhenUserEmailAlreadyExists() {
        Enquiry enquiry = new Enquiry(
                "Raj Kumar",
                "Maple Packaging Ltd",
                "raj@maplepackaging.ca",
                "416-555-0199",
                "Wholesaler",
                "Natural Rubber Band - 3 tons",
                "Need monthly wholesale supply.");

        when(enquiryRepository.findById(10L)).thenReturn(Optional.of(enquiry));
        when(userRepository.existsByEmail("raj@maplepackaging.ca")).thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> enquiryService.convertEnquiryToCustomer(10L));

        assertEquals("A user already exists with this email address", exception.getMessage());

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void linkEnquiryToCustomerForAdminLinksExistingCustomer() {
        Enquiry enquiry = new Enquiry(
                "Raj Kumar",
                "Maple Packaging Ltd",
                "raj@maplepackaging.ca",
                "416-555-0199",
                "Wholesaler",
                "Natural Rubber Band - 3 tons",
                "Need monthly wholesale supply.");

        Customer customer = new Customer(
                new User("Raj Kumar", "raj@maplepackaging.ca", "encoded-password", UserRole.CUSTOMER),
                "Maple Packaging Ltd",
                "Wholesaler");

        ReflectionTestUtils.setField(enquiry, "id", 10L);
        ReflectionTestUtils.setField(customer, "id", 25L);

        when(enquiryRepository.findById(10L)).thenReturn(Optional.of(enquiry));
        when(customerRepository.findById(25L)).thenReturn(Optional.of(customer));
        when(enquiryRepository.save(enquiry)).thenReturn(enquiry);

        EnquiryResponseDto response = enquiryService.linkEnquiryToCustomerForAdmin(10L, 25L);

        assertEquals(25L, response.getCustomerId());
        assertEquals(EnquiryStatus.IN_REVIEW, response.getStatus());
        assertEquals(25L, enquiry.getCustomerId());

        verify(enquiryRepository).save(enquiry);
    }

    @Test
    void linkEnquiryToCustomerForAdminRejectsDifferentLinkedCustomer() {
        Enquiry enquiry = new Enquiry(
                "Raj Kumar",
                "Maple Packaging Ltd",
                "raj@maplepackaging.ca",
                "416-555-0199",
                "Wholesaler",
                "Natural Rubber Band - 3 tons",
                "Need monthly wholesale supply.");

        Customer customer = new Customer(
                new User("Priya Shah", "priya@packaging.ca", "encoded-password", UserRole.CUSTOMER),
                "Metro Packaging Ltd",
                "Distributor");

        ReflectionTestUtils.setField(enquiry, "customerId", 25L);
        ReflectionTestUtils.setField(customer, "id", 30L);

        when(enquiryRepository.findById(10L)).thenReturn(Optional.of(enquiry));
        when(customerRepository.findById(30L)).thenReturn(Optional.of(customer));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> enquiryService.linkEnquiryToCustomerForAdmin(10L, 30L));

        assertEquals("Enquiry is already linked to another customer", exception.getMessage());

        verify(enquiryRepository, never()).save(any(Enquiry.class));
    }

    private CreateEnquiryRequestDto createRequestDto() {
        CreateEnquiryRequestDto requestDto = new CreateEnquiryRequestDto();

        ReflectionTestUtils.setField(requestDto, "fullName", "Raj Kumar");
        ReflectionTestUtils.setField(requestDto, "companyName", "Maple Packaging Ltd");
        ReflectionTestUtils.setField(requestDto, "emailAddress", "raj@maplepackaging.ca");
        ReflectionTestUtils.setField(requestDto, "phoneNumber", "416-555-0199");
        ReflectionTestUtils.setField(requestDto, "companyType", "Wholesaler");
        ReflectionTestUtils.setField(
                requestDto,
                "productsRequired",
                "Natural Rubber Band, Red Rubber Band - 3 tons");
        ReflectionTestUtils.setField(requestDto, "message", "Need monthly wholesale supply.");
        ReflectionTestUtils.setField(
                requestDto,
                "productItems",
                java.util.List.of(createProductItemDto()));

        return requestDto;
    }

    private com.mjav.rubberband.dto.CreateEnquiryProductItemDto createProductItemDto() {
        com.mjav.rubberband.dto.CreateEnquiryProductItemDto productItemDto =
                new com.mjav.rubberband.dto.CreateEnquiryProductItemDto();

        ReflectionTestUtils.setField(productItemDto, "productName", "Natural Rubber Band");
        ReflectionTestUtils.setField(productItemDto, "color", "Natural");
        ReflectionTestUtils.setField(productItemDto, "size", "Large");
        ReflectionTestUtils.setField(productItemDto, "quantity", "3 tons");

        return productItemDto;
    }
}
