package com.mjav.rubberband.dto;

import com.mjav.rubberband.enums.UserRole;

public class LoginResponseDto {

    private Long userId;
    private String fullName;
    private String email;
    private UserRole role;
    private String message;
    private String token;

    public LoginResponseDto(
            Long userId,
            String fullName,
            String email,
            UserRole role,
            String message,
            String token) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.message = message;
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }
}
