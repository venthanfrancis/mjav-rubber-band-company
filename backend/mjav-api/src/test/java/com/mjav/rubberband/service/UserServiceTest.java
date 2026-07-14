package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminUserResponseDto;
import com.mjav.rubberband.dto.CreateUserRequestDto;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.BadRequestException;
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
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder);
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
                        && user.isActive()));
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
}
