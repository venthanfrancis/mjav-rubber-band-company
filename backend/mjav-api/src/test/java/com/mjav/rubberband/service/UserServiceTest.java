package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminUserResponseDto;
import com.mjav.rubberband.dto.CreateUserRequestDto;
import com.mjav.rubberband.dto.PendingAccountResponseDto;
import com.mjav.rubberband.dto.RegisterCustomerRequestDto;
import com.mjav.rubberband.dto.RegistrationResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserAccountStatus;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccountApprovalEmailService accountApprovalEmailService;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, customerRepository, passwordEncoder, accountApprovalEmailService);
    }

    @Test
    void createUserForAdminHashesPasswordAndNormalizesEmail() {
        CreateUserRequestDto requestDto = createUserRequest(
                "Staff User",
                " Staff@MJAV.ca ",
                "Staff@12345",
                UserRole.STAFF);

        when(userRepository.existsByEmail("staff@mjav.ca")).thenReturn(false);
        when(passwordEncoder.encode("Staff@12345")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            ReflectionTestUtils.setField(savedUser, "id", 25L);
            return savedUser;
        });

        AdminUserResponseDto response = userService.createUserForAdmin(requestDto);

        assertEquals(25L, response.getUserId());
        assertEquals("Staff User", response.getFullName());
        assertEquals("staff@mjav.ca", response.getEmail());
        assertEquals(UserRole.STAFF, response.getRole());

        verify(userRepository).save(argThat(user ->
                user.getFullName().equals("Staff User")
                        && user.getEmail().equals("staff@mjav.ca")
                        && user.getPassword().equals("encoded-password")
                        && user.getRole() == UserRole.STAFF
                        && user.isActive()
                        && user.getAccountStatus() == UserAccountStatus.APPROVED));
    }

    @Test
    void registerCustomerAccountCreatesPendingCustomerWithHashedPassword() {
        RegisterCustomerRequestDto requestDto = createRegisterCustomerRequest(
                "ABC Wholesale",
                "Test Buyer",
                "Buyer@Test.com",
                "4165550101",
                "Customer@12345",
                "Customer@12345");

        when(userRepository.existsByEmail("buyer@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Customer@12345")).thenReturn("encoded-customer-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            ReflectionTestUtils.setField(savedUser, "id", 30L);
            return savedUser;
        });

        RegistrationResponseDto response = userService.registerCustomerAccount(requestDto);

        assertEquals(
                "Your account has been created successfully and is waiting for admin approval. You can close this page. We will notify you after your account is approved.",
                response.getMessage());

        verify(userRepository).save(argThat(user ->
                user.getFullName().equals("Test Buyer")
                        && user.getEmail().equals("buyer@test.com")
                        && user.getPassword().equals("encoded-customer-password")
                        && user.getRole() == UserRole.CUSTOMER
                        && !user.isActive()
                        && user.getAccountStatus() == UserAccountStatus.PENDING));

        verify(customerRepository).save(argThat(customer ->
                customer.getCompanyName().equals("ABC Wholesale")
                        && customer.getPhone().equals("4165550101")
                        && !customer.isActive()));
    }

    @Test
    void registerCustomerAccountRejectsMismatchedPasswords() {
        RegisterCustomerRequestDto requestDto = createRegisterCustomerRequest(
                "ABC Wholesale",
                "Test Buyer",
                "buyer@test.com",
                "4165550101",
                "Customer@12345",
                "Different@12345");

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> userService.registerCustomerAccount(requestDto));

        assertEquals("Passwords do not match.", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void approveCustomerAccountForAdminMarksUserAndCustomerActive() {
        User user = new User("Test Buyer", "buyer@test.com", "encoded-password", UserRole.CUSTOMER);
        user.setAccountStatus(UserAccountStatus.PENDING);
        user.setActive(false);
        ReflectionTestUtils.setField(user, "id", 30L);

        Customer customer = new Customer(user, "ABC Wholesale", "Wholesaler");
        customer.setPhone("4165550101");
        customer.setActive(false);
        ReflectionTestUtils.setField(customer, "id", 50L);

        when(userRepository.findById(30L)).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(userRepository.save(user)).thenReturn(user);

        PendingAccountResponseDto response = userService.approveCustomerAccountForAdmin(30L);

        assertEquals(UserAccountStatus.APPROVED, response.getAccountStatus());
        assertEquals(true, user.isActive());
        assertEquals(true, customer.isActive());
        verify(accountApprovalEmailService).sendApprovedEmail(user, customer);
    }

    @Test
    void rejectCustomerAccountForAdminMarksAccountRejected() {
        User user = new User("Test Buyer", "buyer@test.com", "encoded-password", UserRole.CUSTOMER);
        user.setAccountStatus(UserAccountStatus.PENDING);
        ReflectionTestUtils.setField(user, "id", 30L);

        Customer customer = new Customer(user, "ABC Wholesale", "Wholesaler");
        customer.setPhone("4165550101");
        ReflectionTestUtils.setField(customer, "id", 50L);

        when(userRepository.findById(30L)).thenReturn(Optional.of(user));
        when(customerRepository.findByUser(user)).thenReturn(Optional.of(customer));
        when(userRepository.save(user)).thenReturn(user);

        PendingAccountResponseDto response = userService.rejectCustomerAccountForAdmin(30L);

        assertEquals(UserAccountStatus.REJECTED, response.getAccountStatus());
        assertEquals(false, user.isActive());
        assertEquals(false, customer.isActive());
        verify(accountApprovalEmailService).sendRejectedEmail(user, customer);
    }

    @Test
    void createUserForAdminRejectsDuplicateEmail() {
        CreateUserRequestDto requestDto = createUserRequest(
                "Existing User",
                "existing@mjav.ca",
                "Password@123",
                UserRole.CUSTOMER);

        when(userRepository.existsByEmail("existing@mjav.ca")).thenReturn(true);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> userService.createUserForAdmin(requestDto));

        assertEquals("User email already exists", exception.getMessage());

        verify(passwordEncoder, never()).encode("Password@123");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUserRoleForAdminChangesRole() {
        User user = new User("Customer User", "customer@mjav.ca", "encoded-password", UserRole.CUSTOMER);
        ReflectionTestUtils.setField(user, "id", 10L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        AdminUserResponseDto response = userService.updateUserRoleForAdmin(10L, UserRole.STAFF);

        assertEquals(10L, response.getUserId());
        assertEquals(UserRole.STAFF, response.getRole());

        verify(userRepository).save(user);
    }

    @Test
    void updateUserStatusForAdminChangesActiveFlag() {
        User user = new User("Staff User", "staff@mjav.ca", "encoded-password", UserRole.STAFF);
        ReflectionTestUtils.setField(user, "id", 11L);

        when(userRepository.findById(11L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        AdminUserResponseDto response = userService.updateUserStatusForAdmin(11L, false);

        assertEquals(11L, response.getUserId());
        assertEquals(false, response.isActive());

        verify(userRepository).save(user);
    }

    private CreateUserRequestDto createUserRequest(
            String fullName,
            String email,
            String password,
            UserRole role) {
        CreateUserRequestDto requestDto = new CreateUserRequestDto();

        ReflectionTestUtils.setField(requestDto, "fullName", fullName);
        ReflectionTestUtils.setField(requestDto, "email", email);
        ReflectionTestUtils.setField(requestDto, "password", password);
        ReflectionTestUtils.setField(requestDto, "role", role);

        return requestDto;
    }

    private RegisterCustomerRequestDto createRegisterCustomerRequest(
            String companyName,
            String fullName,
            String email,
            String phoneNumber,
            String password,
            String confirmPassword) {
        RegisterCustomerRequestDto requestDto = new RegisterCustomerRequestDto();

        ReflectionTestUtils.setField(requestDto, "companyName", companyName);
        ReflectionTestUtils.setField(requestDto, "fullName", fullName);
        ReflectionTestUtils.setField(requestDto, "email", email);
        ReflectionTestUtils.setField(requestDto, "phoneNumber", phoneNumber);
        ReflectionTestUtils.setField(requestDto, "password", password);
        ReflectionTestUtils.setField(requestDto, "confirmPassword", confirmPassword);

        return requestDto;
    }
}
