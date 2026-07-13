package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.AdminReportDetailsDto;
import com.mjav.rubberband.dto.AdminReportSummaryDto;
import com.mjav.rubberband.service.AdminReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final AdminReportService adminReportService;

    public AdminReportController(AdminReportService adminReportService) {
        this.adminReportService = adminReportService;
    }

    @GetMapping("/summary")
    public AdminReportSummaryDto getSummary() {
        return adminReportService.getSummary();
    }

    @GetMapping("/details")
    public AdminReportDetailsDto getDetails() {
        return adminReportService.getDetails();
    }
}
