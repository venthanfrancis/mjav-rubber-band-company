package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.RegisterCustomerRequestDto;
import com.mjav.rubberband.dto.RegistrationResponseDto;
import com.mjav.rubberband.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public RegistrationResponseDto registerCustomer(@Valid @RequestBody RegisterCustomerRequestDto requestDto) {
        return userService.registerCustomerAccount(requestDto);
    }
}
