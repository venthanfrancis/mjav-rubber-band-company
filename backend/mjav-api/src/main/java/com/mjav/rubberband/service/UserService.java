package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.UserResponseDto;
import com.mjav.rubberband.entity.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    public UserResponseDto convertToResponseDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt());
    }
}