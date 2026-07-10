package com.mjav.rubberband.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SupportMessageRequestDto {

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must be 255 characters or less")
    private String subject;

    @NotBlank(message = "Message is required")
    @Size(max = 3000, message = "Message must be 3000 characters or less")
    private String message;

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }
}
