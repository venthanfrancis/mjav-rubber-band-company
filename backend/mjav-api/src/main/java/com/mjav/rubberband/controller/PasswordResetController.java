package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.ForgotPasswordRequestDto;
import com.mjav.rubberband.dto.PasswordResetResponseDto;
import com.mjav.rubberband.dto.ResetPasswordRequestDto;
import com.mjav.rubberband.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public PasswordResetResponseDto forgotPassword(@Valid @RequestBody ForgotPasswordRequestDto requestDto) {
        return passwordResetService.requestPasswordReset(requestDto);
    }

    @PostMapping("/reset-password")
    public PasswordResetResponseDto resetPassword(@Valid @RequestBody ResetPasswordRequestDto requestDto) {
        return passwordResetService.resetPassword(requestDto);
    }
}
