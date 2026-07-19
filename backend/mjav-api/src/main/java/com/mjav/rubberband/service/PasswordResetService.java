package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.ForgotPasswordRequestDto;
import com.mjav.rubberband.dto.PasswordResetResponseDto;
import com.mjav.rubberband.dto.ResetPasswordRequestDto;
import com.mjav.rubberband.entity.PasswordResetToken;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.repository.PasswordResetTokenRepository;
import com.mjav.rubberband.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class PasswordResetService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetService.class);
    private static final String RESET_LINK_SENT_MESSAGE = "Password reset link sent.";
    private static final String PASSWORD_CHANGED_MESSAGE = "Password changed successfully.";
    private static final String INVALID_TOKEN_MESSAGE = "Invalid or expired reset link.";

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String resetPasswordUrl;
    private final String mailFrom;
    private final int tokenExpiryMinutes;
    private final boolean mailEnabled;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender,
            @Value("${mjav.password-reset.url:http://localhost:4200/reset-password}") String resetPasswordUrl,
            @Value("${mjav.password-reset.expiry-minutes:30}") int tokenExpiryMinutes,
            @Value("${mjav.mail.from:no-reply@mjav.ca}") String mailFrom,
            @Value("${mjav.mail.enabled:false}") boolean mailEnabled) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.resetPasswordUrl = resetPasswordUrl;
        this.tokenExpiryMinutes = tokenExpiryMinutes;
        this.mailFrom = mailFrom;
        this.mailEnabled = mailEnabled;
    }

    @Transactional
    public PasswordResetResponseDto requestPasswordReset(ForgotPasswordRequestDto requestDto) {
        String email = normalizeEmail(requestDto.getEmail());
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty() || !optionalUser.get().isActive()) {
            return new PasswordResetResponseDto(RESET_LINK_SENT_MESSAGE);
        }

        User user = optionalUser.get();
        LocalDateTime now = LocalDateTime.now();

        passwordResetTokenRepository.findByUserAndUsedAtIsNull(user)
                .forEach((existingToken) -> existingToken.markUsed(now));

        String rawToken = generateRawToken();
        PasswordResetToken resetToken = new PasswordResetToken(
                user,
                hashToken(rawToken),
                now.plusMinutes(tokenExpiryMinutes));

        passwordResetTokenRepository.save(resetToken);
        sendResetEmail(user, rawToken);

        return new PasswordResetResponseDto(RESET_LINK_SENT_MESSAGE);
    }

    @Transactional
    public PasswordResetResponseDto resetPassword(ResetPasswordRequestDto requestDto) {
        if (!requestDto.getNewPassword().equals(requestDto.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match.");
        }

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenHashAndUsedAtIsNull(hashToken(requestDto.getToken()))
                .orElseThrow(() -> new BadRequestException(INVALID_TOKEN_MESSAGE));

        LocalDateTime now = LocalDateTime.now();

        if (resetToken.isExpired(now)) {
            resetToken.markUsed(now);
            throw new BadRequestException(INVALID_TOKEN_MESSAGE);
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(requestDto.getNewPassword()));
        resetToken.markUsed(now);

        return new PasswordResetResponseDto(PASSWORD_CHANGED_MESSAGE);
    }

    private void sendResetEmail(User user, String rawToken) {
        String resetLink = resetPasswordUrl + "?token=" + rawToken;

        if (!mailEnabled) {
            LOGGER.info("Password reset email is disabled. Reset link for {}: {}", user.getEmail(), resetLink);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(user.getEmail());
        message.setSubject("Reset your MJAV password");
        message.setText("""
                Hello %s,

                Use this link to reset your MJAV portal password:
                %s

                This link expires in %d minutes. If you did not request this, you can ignore this email.
                """.formatted(user.getFullName(), resetLink, tokenExpiryMinutes));

        mailSender.send(message);
    }

    private String generateRawToken() {
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashedBytes);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 hashing is not available", exception);
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
