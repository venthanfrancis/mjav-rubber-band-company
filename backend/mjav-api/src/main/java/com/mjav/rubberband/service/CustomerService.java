package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminCustomerResponseDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.UpdateCustomerRequestDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

    public CustomerResponseDto updateCurrentCustomerProfile(
            String email,
            UpdateCustomerRequestDto requestDto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));

        updateCustomerFields(customer, requestDto);

        Customer savedCustomer = customerRepository.save(customer);

        return convertToResponseDto(savedCustomer);
    }

    public List<AdminCustomerResponseDto> getAllCustomersForAdmin() {
        return customerRepository.findAll(PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(this::mapToAdminCustomerResponseDto)
                .toList();
    }

    public AdminCustomerResponseDto getCustomerByIdForAdmin(Long customerId) {
        Customer customer = findCustomerById(customerId);

        return mapToAdminCustomerResponseDto(customer);
    }

    public AdminCustomerResponseDto updateCustomerForAdmin(
            Long customerId,
            UpdateCustomerRequestDto requestDto) {
        Customer customer = findCustomerById(customerId);

        updateCustomerFields(customer, requestDto);

        Customer savedCustomer = customerRepository.save(customer);

        return mapToAdminCustomerResponseDto(savedCustomer);
    }

    public AdminCustomerResponseDto updateCustomerStatusForAdmin(Long customerId, boolean active) {
        Customer customer = findCustomerById(customerId);
        customer.setActive(active);

        Customer savedCustomer = customerRepository.save(customer);

        return mapToAdminCustomerResponseDto(savedCustomer);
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

    private Customer findCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
    }

    private void updateCustomerFields(Customer customer, UpdateCustomerRequestDto requestDto) {
        customer.setCompanyName(requestDto.getCompanyName().trim());
        customer.setCompanyType(requestDto.getCompanyType().trim());
        customer.setPhone(trimNullable(requestDto.getPhone()));
        customer.setAddressLine1(trimNullable(requestDto.getAddressLine1()));
        customer.setAddressLine2(trimNullable(requestDto.getAddressLine2()));
        customer.setCity(trimNullable(requestDto.getCity()));
        customer.setProvince(trimNullable(requestDto.getProvince()));
        customer.setPostalCode(trimNullable(requestDto.getPostalCode()));
        customer.setCountry(trimNullable(requestDto.getCountry()));
    }

    private String trimNullable(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }
}
