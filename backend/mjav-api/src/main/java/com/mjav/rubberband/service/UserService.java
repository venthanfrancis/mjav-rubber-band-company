package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminUserResponseDto;
import com.mjav.rubberband.dto.CreateUserRequestDto;
import com.mjav.rubberband.dto.UserResponseDto;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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

    public AdminUserResponseDto createUserForAdmin(CreateUserRequestDto requestDto) {
        String normalizedEmail = requestDto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("User email already exists");
        }

        User user = new User(
                requestDto.getFullName().trim(),
                normalizedEmail,
                passwordEncoder.encode(requestDto.getPassword()),
                requestDto.getRole());

        User savedUser = userRepository.save(user);

        return mapToAdminUserResponseDto(savedUser);
    }

    public AdminUserResponseDto updateUserRoleForAdmin(Long userId, UserRole role) {
        User user = findUserById(userId);
        user.setRole(role);

        User savedUser = userRepository.save(user);

        return mapToAdminUserResponseDto(savedUser);
    }

    public AdminUserResponseDto updateUserStatusForAdmin(Long userId, boolean active) {
        User user = findUserById(userId);
        user.setActive(active);

        User savedUser = userRepository.save(user);

        return mapToAdminUserResponseDto(savedUser);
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

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
