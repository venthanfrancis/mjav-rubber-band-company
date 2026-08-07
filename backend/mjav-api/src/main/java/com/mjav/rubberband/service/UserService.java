package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminUserResponseDto;
import com.mjav.rubberband.dto.CreateUserRequestDto;
import com.mjav.rubberband.dto.PendingAccountResponseDto;
import com.mjav.rubberband.dto.RegisterCustomerRequestDto;
import com.mjav.rubberband.dto.RegistrationResponseDto;
import com.mjav.rubberband.dto.UserResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserAccountStatus;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountApprovalEmailService accountApprovalEmailService;

    public UserService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            AccountApprovalEmailService accountApprovalEmailService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountApprovalEmailService = accountApprovalEmailService;
    }

    public List<AdminUserResponseDto> getAllUsersForAdmin() {
        return userRepository.findAll(PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(this::mapToAdminUserResponseDto)
                .toList();
    }

    public AdminUserResponseDto getUserByIdForAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return mapToAdminUserResponseDto(user);
    }

    public AdminUserResponseDto createUserForAdmin(CreateUserRequestDto requestDto) {
        String normalizedEmail = requestDto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("User email already exists");
        }

        User user = new User(
                requestDto.getFullName().trim(),
                normalizedEmail,
                passwordEncoder.encode(requestDto.getPassword()),
                requestDto.getRole());
        user.setAccountStatus(UserAccountStatus.APPROVED);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return mapToAdminUserResponseDto(savedUser);
    }

    @Transactional
    public RegistrationResponseDto registerCustomerAccount(RegisterCustomerRequestDto requestDto) {
        if (!requestDto.getPassword().equals(requestDto.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match.");
        }

        String normalizedEmail = requestDto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email is already registered.");
        }

        User user = new User(
                requestDto.getFullName().trim(),
                normalizedEmail,
                passwordEncoder.encode(requestDto.getPassword()),
                UserRole.CUSTOMER);
        user.setAccountStatus(UserAccountStatus.PENDING);
        user.setActive(false);

        User savedUser = userRepository.save(user);

        Customer customer = new Customer(
                savedUser,
                requestDto.getCompanyName().trim(),
                "Wholesaler");
        customer.setPhone(requestDto.getPhoneNumber().trim());
        customer.setActive(false);
        customerRepository.save(customer);

        return new RegistrationResponseDto(
                "Your account has been created successfully and is waiting for admin approval. You can close this page. We will notify you after your account is approved.");
    }

    public List<PendingAccountResponseDto> getPendingCustomerAccountsForAdmin() {
        return userRepository.findByAccountStatus(UserAccountStatus.PENDING)
                .stream()
                .filter((user) -> user.getRole() == UserRole.CUSTOMER)
                .map(this::mapToPendingAccountResponseDto)
                .toList();
    }

    @Transactional
    public PendingAccountResponseDto approveCustomerAccountForAdmin(Long userId) {
        User user = findPendingCustomerUser(userId);
        Customer customer = findCustomerByUser(user);

        user.setAccountStatus(UserAccountStatus.APPROVED);
        user.setActive(true);
        customer.setActive(true);

        User savedUser = userRepository.save(user);
        customerRepository.save(customer);
        accountApprovalEmailService.sendApprovedEmail(savedUser, customer);

        return mapToPendingAccountResponseDto(savedUser);
    }

    @Transactional
    public PendingAccountResponseDto rejectCustomerAccountForAdmin(Long userId) {
        User user = findPendingCustomerUser(userId);
        Customer customer = findCustomerByUser(user);

        user.setAccountStatus(UserAccountStatus.REJECTED);
        user.setActive(false);
        customer.setActive(false);

        User savedUser = userRepository.save(user);
        customerRepository.save(customer);
        accountApprovalEmailService.sendRejectedEmail(savedUser, customer);

        return mapToPendingAccountResponseDto(savedUser);
    }

    public AdminUserResponseDto updateUserRoleForAdmin(Long userId, UserRole role) {
        User user = findUserById(userId);
        user.setRole(role);

        User savedUser = userRepository.save(user);

        return mapToAdminUserResponseDto(savedUser);
    }

    public AdminUserResponseDto updateUserStatusForAdmin(Long userId, boolean active) {
        User user = findUserById(userId);
        user.setActive(active);

        if (active) {
            user.setAccountStatus(UserAccountStatus.APPROVED);
        }

        User savedUser = userRepository.save(user);

        return mapToAdminUserResponseDto(savedUser);
    }

    public UserResponseDto convertToResponseDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getAccountStatus(),
                user.getCreatedAt());
    }

    private AdminUserResponseDto mapToAdminUserResponseDto(User user) {
        return new AdminUserResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getAccountStatus(),
                user.getCreatedAt());
    }

    private PendingAccountResponseDto mapToPendingAccountResponseDto(User user) {
        Customer customer = findCustomerByUser(user);

        return new PendingAccountResponseDto(
                user.getId(),
                customer.getId(),
                customer.getCompanyName(),
                user.getFullName(),
                user.getEmail(),
                customer.getPhone(),
                user.getAccountStatus(),
                user.getCreatedAt());
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private User findPendingCustomerUser(Long userId) {
        User user = findUserById(userId);

        if (user.getRole() != UserRole.CUSTOMER) {
            throw new BadRequestException("Only customer accounts can be approved or rejected");
        }

        if (user.getAccountStatus() != UserAccountStatus.PENDING) {
            throw new BadRequestException("Only pending accounts can be approved or rejected");
        }

        return user;
    }

    private Customer findCustomerByUser(User user) {
        return customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer account not found"));
    }
}
