package com.mjav.rubberband.controller;

import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.service.CustomerService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/api/customers/sample")
    public CustomerResponseDto getSampleCustomer() {
        User sampleUser = new User(
                "ABC Wholesale Buyer",
                "buyer@abcwholesale.ca",
                "hidden-password",
                UserRole.CUSTOMER);

        Customer sampleCustomer = new Customer(
                sampleUser,
                "ABC Wholesale Ltd",
                "Wholesaler");

        return customerService.convertToResponseDto(sampleCustomer);
    }

    @GetMapping("/api/customers/me")
    public CustomerResponseDto getCurrentCustomerProfile(Authentication authentication) {
        return customerService.getCurrentCustomerProfile(authentication.getName());
    }
}
