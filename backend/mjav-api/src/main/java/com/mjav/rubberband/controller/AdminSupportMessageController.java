package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.AdminSupportMessageRequestDto;
import com.mjav.rubberband.dto.SupportMessageResponseDto;
import com.mjav.rubberband.entity.SupportMessageStatus;
import com.mjav.rubberband.service.SupportMessageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/support-messages")
public class AdminSupportMessageController {

    private final SupportMessageService supportMessageService;

    public AdminSupportMessageController(SupportMessageService supportMessageService) {
        this.supportMessageService = supportMessageService;
    }

    @GetMapping
    public List<SupportMessageResponseDto> getAllMessages() {
        return supportMessageService.getAllMessagesForAdmin();
    }

    @PostMapping
    public SupportMessageResponseDto createMessage(
            @Valid @RequestBody AdminSupportMessageRequestDto requestDto) {
        return supportMessageService.createMessageForAdmin(requestDto);
    }

    @PatchMapping("/{messageId}/status")
    public SupportMessageResponseDto updateMessageStatus(
            @PathVariable Long messageId,
            @RequestParam SupportMessageStatus status) {
        return supportMessageService.updateMessageStatusForAdmin(messageId, status);
    }
}
