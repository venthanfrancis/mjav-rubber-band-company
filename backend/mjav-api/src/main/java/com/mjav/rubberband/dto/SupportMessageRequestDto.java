package com.mjav.rubberband.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SupportMessageRequestDto {

    @NotBlank(message = "Subject is required")
    @Size(max = 160, message = "Subject must be 160 characters or less")
    private String subject;

    @NotBlank(message = "Message is required")
    @Size(max = 2000, message = "Message must be 2000 characters or less")
    private String message;

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }
}
