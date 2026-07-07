package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.entity.Customer;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    public CustomerResponseDto convertToResponseDto(Customer customer) {
        return new CustomerResponseDto(
                customer.getId(),
                customer.getUser().getId(),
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
}