package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.CreateEnquiryRequestDto;
import com.mjav.rubberband.dto.CreateEnquiryProductItemDto;
import com.mjav.rubberband.dto.CustomerEnquiryRequestDto;
import com.mjav.rubberband.dto.CustomerResponseDto;
import com.mjav.rubberband.dto.EnquiryProductItemResponseDto;
import com.mjav.rubberband.dto.EnquiryResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.Enquiry;
import com.mjav.rubberband.entity.EnquiryProductItem;
import com.mjav.rubberband.entity.EnquiryStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.EnquiryRepository;
import com.mjav.rubberband.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class EnquiryService {

    private final EnquiryRepository enquiryRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final CustomerService customerService;
    private final PasswordEncoder passwordEncoder;

    public EnquiryService(
            EnquiryRepository enquiryRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository,
            CustomerService customerService,
            PasswordEncoder passwordEncoder) {
        this.enquiryRepository = enquiryRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.customerService = customerService;
        this.passwordEncoder = passwordEncoder;
    }

    public EnquiryResponseDto createEnquiry(CreateEnquiryRequestDto requestDto) {
        Enquiry enquiry = new Enquiry(
                requestDto.getFullName(),
                requestDto.getCompanyName(),
                requestDto.getEmailAddress(),
                requestDto.getPhoneNumber(),
                requestDto.getCompanyType(),
                requestDto.getProductsRequired(),
                requestDto.getMessage());

        if (requestDto.getProductItems() != null) {
            requestDto.getProductItems()
                    .stream()
                    .map(this::mapToProductItem)
                    .forEach(enquiry::addProductItem);
        }

        Enquiry savedEnquiry = enquiryRepository.save(enquiry);

        return mapToResponseDto(savedEnquiry);
    }

    public List<EnquiryResponseDto> getAllEnquiries() {
        return enquiryRepository.findAll(PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public List<EnquiryResponseDto> getAllEnquiriesForAdmin() {
        return getAllEnquiries();
    }

    public List<EnquiryResponseDto> getCurrentCustomerEnquiries(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));

        return enquiryRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public EnquiryResponseDto createCurrentCustomerEnquiry(
            String email,
            CustomerEnquiryRequestDto requestDto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Customer customer = customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));

        Enquiry enquiry = new Enquiry(
                user.getFullName(),
                customer.getCompanyName(),
                user.getEmail(),
                customer.getPhone() == null || customer.getPhone().isBlank()
                        ? "Not provided"
                        : customer.getPhone(),
                customer.getCompanyType(),
                requestDto.getProductsRequired(),
                requestDto.getMessage());

        enquiry.setCustomerId(customer.getId());

        if (requestDto.getProductItems() != null) {
            requestDto.getProductItems()
                    .stream()
                    .map(this::mapToProductItem)
                    .forEach(enquiry::addProductItem);
        }

        Enquiry savedEnquiry = enquiryRepository.save(enquiry);

        return mapToResponseDto(savedEnquiry);
    }

    public EnquiryResponseDto getEnquiryById(Long id) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Enquiry not found"));

        return mapToResponseDto(enquiry);
    }

    public EnquiryResponseDto getEnquiryByIdForAdmin(Long enquiryId) {
        return getEnquiryById(enquiryId);
    }

    private EnquiryResponseDto mapToResponseDto(Enquiry enquiry) {
        return new EnquiryResponseDto(
                enquiry.getId(),
                enquiry.getCustomerId(),
                enquiry.getFullName(),
                enquiry.getCompanyName(),
                enquiry.getEmailAddress(),
                enquiry.getPhoneNumber(),
                enquiry.getCompanyType(),
                enquiry.getProductsRequired(),
                enquiry.getMessage(),
                enquiry.getProductItems()
                        .stream()
                        .map(this::mapToProductItemResponseDto)
                        .toList(),
                enquiry.getStatus(),
                enquiry.getCreatedAt());
    }

    private EnquiryProductItem mapToProductItem(CreateEnquiryProductItemDto productItemDto) {
        return new EnquiryProductItem(
                productItemDto.getProductName(),
                productItemDto.getColor(),
                productItemDto.getSize(),
                productItemDto.getQuantity());
    }

    private EnquiryProductItemResponseDto mapToProductItemResponseDto(EnquiryProductItem productItem) {
        return new EnquiryProductItemResponseDto(
                productItem.getId(),
                productItem.getProductName(),
                productItem.getColor(),
                productItem.getSize(),
                productItem.getQuantity());
    }

    public EnquiryResponseDto updateEnquiryStatus(Long id, EnquiryStatus status) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Enquiry not found"));

        enquiry.setStatus(status);

        Enquiry savedEnquiry = enquiryRepository.save(enquiry);

        return mapToResponseDto(savedEnquiry);
    }

    public EnquiryResponseDto updateEnquiryStatusForAdmin(Long enquiryId, EnquiryStatus status) {
        return updateEnquiryStatus(enquiryId, status);
    }

    @Transactional
    public CustomerResponseDto convertEnquiryToCustomer(Long enquiryId) {
        Enquiry enquiry = enquiryRepository.findById(enquiryId)
                .orElseThrow(() -> new NotFoundException("Enquiry not found"));

        if (enquiry.getCustomerId() != null) {
            throw new BadRequestException("Enquiry is already linked to a customer");
        }

        if (userRepository.existsByEmail(enquiry.getEmailAddress())) {
            throw new BadRequestException("A user already exists with this email address");
        }

        String temporaryPassword = UUID.randomUUID().toString();
        String encodedPassword = passwordEncoder.encode(temporaryPassword);

        User user = new User(
                enquiry.getFullName(),
                enquiry.getEmailAddress(),
                encodedPassword,
                UserRole.CUSTOMER);

        User savedUser = userRepository.save(user);

        Customer customer = new Customer(
                savedUser,
                enquiry.getCompanyName(),
                enquiry.getCompanyType());

        Customer savedCustomer = customerRepository.save(customer);

        enquiry.setCustomerId(savedCustomer.getId());
        enquiryRepository.save(enquiry);

        return customerService.convertToResponseDto(savedCustomer);
    }

    public EnquiryResponseDto linkEnquiryToCustomerForAdmin(Long enquiryId, Long customerId) {
        Enquiry enquiry = enquiryRepository.findById(enquiryId)
                .orElseThrow(() -> new NotFoundException("Enquiry not found"));

        customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        if (enquiry.getCustomerId() != null && !enquiry.getCustomerId().equals(customerId)) {
            throw new BadRequestException("Enquiry is already linked to another customer");
        }

        enquiry.setCustomerId(customerId);

        if (enquiry.getStatus() == EnquiryStatus.NEW) {
            enquiry.setStatus(EnquiryStatus.IN_REVIEW);
        }

        Enquiry savedEnquiry = enquiryRepository.save(enquiry);

        return mapToResponseDto(savedEnquiry);
    }
}
