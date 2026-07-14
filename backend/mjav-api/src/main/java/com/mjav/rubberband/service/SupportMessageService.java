package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.AdminSupportMessageRequestDto;
import com.mjav.rubberband.dto.SupportMessageRequestDto;
import com.mjav.rubberband.dto.SupportMessageResponseDto;
import com.mjav.rubberband.dto.InvoiceResponseDto;
import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.SupportMessage;
import com.mjav.rubberband.entity.SupportMessageStatus;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.exception.NotFoundException;
import com.mjav.rubberband.repository.CustomerRepository;
import com.mjav.rubberband.repository.SupportMessageRepository;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupportMessageService {

    private final SupportMessageRepository supportMessageRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public SupportMessageService(
            SupportMessageRepository supportMessageRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository) {
        this.supportMessageRepository = supportMessageRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    public List<SupportMessageResponseDto> getCurrentCustomerMessages(String email) {
        Customer customer = getCustomerByEmail(email);

        return supportMessageRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public List<SupportMessageResponseDto> getAllMessagesForAdmin() {
        return supportMessageRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public SupportMessageResponseDto createCurrentCustomerMessage(
            String email,
            SupportMessageRequestDto requestDto) {
        Customer customer = getCustomerByEmail(email);

        SupportMessage supportMessage = new SupportMessage(
                customer.getId(),
                requestDto.getSubject(),
                requestDto.getMessage());

        SupportMessage savedMessage = supportMessageRepository.save(supportMessage);

        return mapToResponseDto(savedMessage);
    }

    public SupportMessageResponseDto createInvoiceReminderForAdmin(InvoiceResponseDto invoice) {
        String subject = "Payment reminder for " + invoice.getInvoiceNumber();
        String message = "This is a reminder for invoice " + invoice.getInvoiceNumber()
                + " with a total amount of " + invoice.getCurrency() + " "
                + invoice.getTotalAmount().toPlainString()
                + ". The due date is " + invoice.getDueDate()
                + ". Please contact MJAV if you need payment or delivery support.";

        SupportMessage supportMessage = new SupportMessage(
                invoice.getCustomerId(),
                subject,
                message);

        SupportMessage savedMessage = supportMessageRepository.save(supportMessage);

        return mapToResponseDto(savedMessage);
    }

    public SupportMessageResponseDto createMessageForAdmin(AdminSupportMessageRequestDto requestDto) {
        customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        SupportMessage supportMessage = new SupportMessage(
                requestDto.getCustomerId(),
                requestDto.getSubject().trim(),
                requestDto.getMessage().trim());

        SupportMessage savedMessage = supportMessageRepository.save(supportMessage);

        return mapToResponseDto(savedMessage);
    }

    public SupportMessageResponseDto updateMessageStatusForAdmin(
            Long messageId,
            SupportMessageStatus status) {
        SupportMessage supportMessage = supportMessageRepository.findById(messageId)
                .orElseThrow(() -> new NotFoundException("Support message not found"));

        supportMessage.setStatus(status);

        SupportMessage savedMessage = supportMessageRepository.save(supportMessage);

        return mapToResponseDto(savedMessage);
    }

    private Customer getCustomerByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return customerRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));
    }

    private SupportMessageResponseDto mapToResponseDto(SupportMessage supportMessage) {
        return new SupportMessageResponseDto(
                supportMessage.getId(),
                supportMessage.getCustomerId(),
                supportMessage.getSubject(),
                supportMessage.getMessage(),
                supportMessage.getStatus(),
                supportMessage.getCreatedAt());
    }
}
