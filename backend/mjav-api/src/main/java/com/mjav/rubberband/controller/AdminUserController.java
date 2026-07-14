package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.AdminUserResponseDto;
import com.mjav.rubberband.dto.CreateUserRequestDto;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<AdminUserResponseDto> getAllUsers() {
        return userService.getAllUsersForAdmin();
    }

    @GetMapping("/{userId}")
    public AdminUserResponseDto getUserById(@PathVariable Long userId) {
        return userService.getUserByIdForAdmin(userId);
    }

    @PostMapping
    public AdminUserResponseDto createUser(@Valid @RequestBody CreateUserRequestDto requestDto) {
        return userService.createUserForAdmin(requestDto);
    }

    @PatchMapping("/{userId}/role")
    public AdminUserResponseDto updateUserRole(
            @PathVariable Long userId,
            @RequestParam UserRole role) {
        return userService.updateUserRoleForAdmin(userId, role);
    }

    @PatchMapping("/{userId}/status")
    public AdminUserResponseDto updateUserStatus(
            @PathVariable Long userId,
            @RequestParam boolean active) {
        return userService.updateUserStatusForAdmin(userId, active);
    }
}
