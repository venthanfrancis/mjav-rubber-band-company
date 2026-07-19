package com.mjav.rubberband.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ForgotPasswordRequestDto {

    @NotBlank(message = "Email address is required")
    @Email(message = "Email address must be valid")
    @Size(max = 160, message = "Email address must be 160 characters or less")
    private String email;

    public String getEmail() {
        return email;
    }
}
