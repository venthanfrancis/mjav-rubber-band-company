package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public CustomerService(
            CustomerRepository customerRepository,
            UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    public CustomerResponseDto getCurrentCustomerProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));

        return convertToResponseDto(customer);
    }

    public List<AdminCustomerResponseDto> getAllCustomersForAdmin() {
        return customerRepository.findAll()
                .stream()
                .map(this::mapToAdminCustomerResponseDto)
                .toList();
    }

    public AdminCustomerResponseDto getCustomerByIdForAdmin(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        return mapToAdminCustomerResponseDto(customer);
    }

    public CustomerResponseDto convertToResponseDto(Customer customer) {
        return new CustomerResponseDto(
                customer.getId(),
                customer.getUser().getId(),
                customer.getUser().getFullName(),
                customer.getUser().getEmail(),
                customer.getCompanyName(),
                customer.getCompanyType(),
                customer.getPhone(),
                customer.getAddressLine1(),
                customer.getAddressLine2(),
                customer.getCity(),
                customer.getProvince(),
                customer.getPostalCode(),
                customer.getCountry(),
                customer.isActive(),
                customer.getCreatedAt());
    }

    private AdminCustomerResponseDto mapToAdminCustomerResponseDto(Customer customer) {
        User user = customer.getUser();

        return new AdminCustomerResponseDto(
                customer.getId(),
                user.getId(),
                customer.getCompanyName(),
                user.getFullName(),
                user.getEmail(),
                customer.getPhone(),
                customer.getCompanyType(),
                customer.isActive(),
                customer.getCreatedAt());
    }
}
