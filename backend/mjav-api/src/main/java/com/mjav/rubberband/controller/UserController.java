package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.UserResponseDto;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/api/users/sample-admin")
    public UserResponseDto getSampleAdminUser() {
        User sampleUser = new User(
                "MJAV Admin",
                "admin@mjav.ca",
                "hidden-password",
                UserRole.ADMIN);

        return userService.convertToResponseDto(sampleUser);
    }
}
