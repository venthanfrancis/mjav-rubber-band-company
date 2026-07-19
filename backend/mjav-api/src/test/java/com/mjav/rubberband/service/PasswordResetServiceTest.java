package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.ForgotPasswordRequestDto;
import com.mjav.rubberband.dto.PasswordResetResponseDto;
import com.mjav.rubberband.dto.ResetPasswordRequestDto;
import com.mjav.rubberband.entity.PasswordResetToken;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.repository.PasswordResetTokenRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JavaMailSender mailSender;

    private PasswordResetService passwordResetService;

    @BeforeEach
    void setUp() {
        passwordResetService = new PasswordResetService(
                userRepository,
                passwordResetTokenRepository,
                passwordEncoder,
                mailSender,
                "http://localhost:4200/reset-password",
                30,
                "no-reply@mjav.ca",
                false);
    }

    @Test
    void requestPasswordResetCreatesTokenForActiveExistingUser() {
        ForgotPasswordRequestDto requestDto = createForgotPasswordRequest("Buyer@Test.com");
        User user = new User("Test Buyer", "buyer@test.com", "$2a$10$oldHash", UserRole.CUSTOMER);

        when(userRepository.findByEmail("buyer@test.com")).thenReturn(Optional.of(user));
        when(passwordResetTokenRepository.findByUserAndUsedAtIsNull(user)).thenReturn(List.of());

        PasswordResetResponseDto response = passwordResetService.requestPasswordReset(requestDto);

        assertEquals("Password reset link sent.", response.getMessage());

        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(passwordResetTokenRepository).save(tokenCaptor.capture());

        PasswordResetToken savedToken = tokenCaptor.getValue();
        assertEquals(user, savedToken.getUser());
        assertNotNull(savedToken.getTokenHash());
        assertEquals(64, savedToken.getTokenHash().length());
        assertTrue(savedToken.getExpiresAt().isAfter(LocalDateTime.now().plusMinutes(25)));
        verify(mailSender, never()).send(org.mockito.ArgumentMatchers.any(org.springframework.mail.SimpleMailMessage.class));
    }

    @Test
    void requestPasswordResetDoesNotRevealMissingEmail() {
        ForgotPasswordRequestDto requestDto = createForgotPasswordRequest("missing@test.com");

        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        PasswordResetResponseDto response = passwordResetService.requestPasswordReset(requestDto);

        assertEquals("Password reset link sent.", response.getMessage());
        verify(passwordResetTokenRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verify(mailSender, never()).send(org.mockito.ArgumentMatchers.any(org.springframework.mail.SimpleMailMessage.class));
    }

    @Test
    void resetPasswordChangesHashAndMarksTokenUsed() throws Exception {
        String rawToken = "sample-reset-token";
        User user = new User("Test Buyer", "buyer@test.com", "$2a$10$oldHash", UserRole.CUSTOMER);
        PasswordResetToken resetToken = new PasswordResetToken(
                user,
                sha256(rawToken),
                LocalDateTime.now().plusMinutes(30));
        ResetPasswordRequestDto requestDto = createResetPasswordRequest(rawToken, "NewPassword123", "NewPassword123");

        when(passwordResetTokenRepository.findByTokenHashAndUsedAtIsNull(sha256(rawToken)))
                .thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("NewPassword123")).thenReturn("$2a$10$newHash");

        PasswordResetResponseDto response = passwordResetService.resetPassword(requestDto);

        assertEquals("Password changed successfully.", response.getMessage());
        assertEquals("$2a$10$newHash", user.getPassword());
        assertNotNull(resetToken.getUsedAt());
        verify(passwordEncoder).encode("NewPassword123");
    }

    @Test
    void resetPasswordRejectsMismatchedPasswords() {
        ResetPasswordRequestDto requestDto = createResetPasswordRequest(
                "sample-reset-token",
                "NewPassword123",
                "DifferentPassword123");

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> passwordResetService.resetPassword(requestDto));

        assertEquals("Passwords do not match.", exception.getMessage());
        verify(passwordResetTokenRepository, never()).findByTokenHashAndUsedAtIsNull(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void resetPasswordRejectsExpiredToken() throws Exception {
        String rawToken = "expired-reset-token";
        User user = new User("Test Buyer", "buyer@test.com", "$2a$10$oldHash", UserRole.CUSTOMER);
        PasswordResetToken resetToken = new PasswordResetToken(
                user,
                sha256(rawToken),
                LocalDateTime.now().minusMinutes(1));
        ResetPasswordRequestDto requestDto = createResetPasswordRequest(rawToken, "NewPassword123", "NewPassword123");

        when(passwordResetTokenRepository.findByTokenHashAndUsedAtIsNull(sha256(rawToken)))
                .thenReturn(Optional.of(resetToken));

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> passwordResetService.resetPassword(requestDto));

        assertEquals("Invalid or expired reset link.", exception.getMessage());
        verify(passwordEncoder, never()).encode(org.mockito.ArgumentMatchers.anyString());
    }

    private ForgotPasswordRequestDto createForgotPasswordRequest(String email) {
        ForgotPasswordRequestDto requestDto = new ForgotPasswordRequestDto();
        ReflectionTestUtils.setField(requestDto, "email", email);
        return requestDto;
    }

    private ResetPasswordRequestDto createResetPasswordRequest(
            String token,
            String newPassword,
            String confirmPassword) {
        ResetPasswordRequestDto requestDto = new ResetPasswordRequestDto();
        ReflectionTestUtils.setField(requestDto, "token", token);
        ReflectionTestUtils.setField(requestDto, "newPassword", newPassword);
        ReflectionTestUtils.setField(requestDto, "confirmPassword", confirmPassword);
        return requestDto;
    }

    private String sha256(String value) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
    }
}
