package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.PendingAccountResponseDto;
import com.mjav.rubberband.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/account-approvals")
public class AdminAccountApprovalController {

    private final UserService userService;

    public AdminAccountApprovalController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/pending")
    public List<PendingAccountResponseDto> getPendingAccounts() {
        return userService.getPendingCustomerAccountsForAdmin();
    }

    @PatchMapping("/{userId}/approve")
    public PendingAccountResponseDto approveAccount(@PathVariable Long userId) {
        return userService.approveCustomerAccountForAdmin(userId);
    }

    @PatchMapping("/{userId}/reject")
    public PendingAccountResponseDto rejectAccount(@PathVariable Long userId) {
        return userService.rejectCustomerAccountForAdmin(userId);
    }
}
