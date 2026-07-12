package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminUserResponseDto;
import com.mjav.rubberband.dto.UserResponseDto;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AdminUserResponseDto> getAllUsersForAdmin() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToAdminUserResponseDto)
                .toList();
    }

    public AdminUserResponseDto getUserByIdForAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return mapToAdminUserResponseDto(user);
    }

    public UserResponseDto convertToResponseDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt());
    }

    private AdminUserResponseDto mapToAdminUserResponseDto(User user) {
        return new AdminUserResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt());
    }
}
