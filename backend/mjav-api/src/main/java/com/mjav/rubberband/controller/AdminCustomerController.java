package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.service.CustomerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final CustomerService customerService;

    public AdminCustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<AdminCustomerResponseDto> getAllCustomers() {
        return customerService.getAllCustomersForAdmin();
    }

    @GetMapping("/{customerId}")
    public AdminCustomerResponseDto getCustomerById(@PathVariable Long customerId) {
        return customerService.getCustomerByIdForAdmin(customerId);
    }
}
