package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.AdminUserResponseDto;
import com.mjav.rubberband.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
