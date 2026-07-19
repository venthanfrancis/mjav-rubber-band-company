package com.mjav.rubberband.dto;

public class PasswordResetResponseDto {

    private final String message;

    public PasswordResetResponseDto(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
