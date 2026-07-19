package com.mjav.rubberband.dto;

public class RegistrationResponseDto {

    private final String message;

    public RegistrationResponseDto(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
