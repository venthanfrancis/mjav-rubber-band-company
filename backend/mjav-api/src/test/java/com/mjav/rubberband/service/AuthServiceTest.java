package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.LoginRequestDto;
import com.mjav.rubberband.dto.LoginResponseDto;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserAccountStatus;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.UnauthorizedException;
import com.mjav.rubberband.repository.UserRepository;
import com.mjav.rubberband.security.JwtService;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void loginReturnsTokenWhenPasswordIsCorrect() {
        LoginRequestDto requestDto = createLoginRequest("admin@mjav.ca", "Admin@12345");

        User user = new User(
                "Admin User",
                "admin@mjav.ca",
                "$2a$10$encodedPasswordValue",
                UserRole.ADMIN);

        when(userRepository.findByEmail("admin@mjav.ca")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Admin@12345", "$2a$10$encodedPasswordValue")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("sample-jwt-token");

        LoginResponseDto response = authService.login(requestDto);

        assertEquals("Admin User", response.getFullName());
        assertEquals("admin@mjav.ca", response.getEmail());
        assertEquals(UserRole.ADMIN, response.getRole());
        assertEquals("Login successful", response.getMessage());
        assertEquals("sample-jwt-token", response.getToken());

        verify(passwordEncoder).matches("Admin@12345", "$2a$10$encodedPasswordValue");
        verify(jwtService).generateToken(user);
    }

    @Test
    void loginThrowsExceptionWhenPasswordIsWrong() {
        LoginRequestDto requestDto = createLoginRequest("admin@mjav.ca", "wrong-password");

        User user = new User(
                "Admin User",
                "admin@mjav.ca",
                "$2a$10$encodedPasswordValue",
                UserRole.ADMIN);

        when(userRepository.findByEmail("admin@mjav.ca")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "$2a$10$encodedPasswordValue")).thenReturn(false);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> authService.login(requestDto));

        assertEquals("Invalid email or password", exception.getMessage());

        verify(passwordEncoder).matches("wrong-password", "$2a$10$encodedPasswordValue");
    }

    @Test
    void loginThrowsExceptionWhenEmailDoesNotExist() {
        LoginRequestDto requestDto = createLoginRequest("missing@mjav.ca", "Admin@12345");

        when(userRepository.findByEmail("missing@mjav.ca")).thenReturn(Optional.empty());

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> authService.login(requestDto));

        assertEquals("Invalid email or password", exception.getMessage());

        verify(passwordEncoder, never()).matches("Admin@12345", "$2a$10$encodedPasswordValue");
    }

    @Test
    void loginThrowsExceptionWhenUserAccountIsInactive() {
        LoginRequestDto requestDto = createLoginRequest("admin@mjav.ca", "Admin@12345");

        User user = new User(
                "Admin User",
                "admin@mjav.ca",
                "$2a$10$encodedPasswordValue",
                UserRole.ADMIN);
        user.setActive(false);

        when(userRepository.findByEmail("admin@mjav.ca")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Admin@12345", "$2a$10$encodedPasswordValue")).thenReturn(true);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> authService.login(requestDto));

        assertEquals("User account is inactive", exception.getMessage());

        verify(passwordEncoder).matches("Admin@12345", "$2a$10$encodedPasswordValue");
        verify(jwtService, never()).generateToken(user);
    }

    @Test
    void loginThrowsExceptionWhenCustomerAccountIsPending() {
        LoginRequestDto requestDto = createLoginRequest("buyer@test.com", "Customer@12345");
        User user = new User("Test Buyer", "buyer@test.com", "$2a$10$encodedPasswordValue", UserRole.CUSTOMER);
        user.setAccountStatus(UserAccountStatus.PENDING);
        user.setActive(false);

        when(userRepository.findByEmail("buyer@test.com")).thenReturn(Optional.of(user));

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> authService.login(requestDto));

        assertEquals("Your account is waiting for admin approval.", exception.getMessage());
        verify(passwordEncoder, never()).matches("Customer@12345", "$2a$10$encodedPasswordValue");
        verify(jwtService, never()).generateToken(user);
    }

    @Test
    void loginThrowsExceptionWhenCustomerAccountIsRejected() {
        LoginRequestDto requestDto = createLoginRequest("buyer@test.com", "Customer@12345");
        User user = new User("Test Buyer", "buyer@test.com", "$2a$10$encodedPasswordValue", UserRole.CUSTOMER);
        user.setAccountStatus(UserAccountStatus.REJECTED);
        user.setActive(false);

        when(userRepository.findByEmail("buyer@test.com")).thenReturn(Optional.of(user));

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> authService.login(requestDto));

        assertEquals("Your account was rejected. Please contact the administrator.", exception.getMessage());
        verify(passwordEncoder, never()).matches("Customer@12345", "$2a$10$encodedPasswordValue");
        verify(jwtService, never()).generateToken(user);
    }

    private LoginRequestDto createLoginRequest(String email, String password) {
        LoginRequestDto requestDto = new LoginRequestDto();
        ReflectionTestUtils.setField(requestDto, "email", email);
        ReflectionTestUtils.setField(requestDto, "password", password);
        return requestDto;
    }
}
