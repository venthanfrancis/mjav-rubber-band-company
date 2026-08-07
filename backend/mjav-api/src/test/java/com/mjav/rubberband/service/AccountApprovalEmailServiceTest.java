package com.mjav.rubberband.service;

import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AccountApprovalEmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private User user;
    private Customer customer;

    void setUp() {
        user = new User("Test Buyer", "buyer@test.com", "$2a$10$hash", UserRole.CUSTOMER);
        customer = new Customer(user, "Test Wholesale Co", "Wholesaler");
    }

    @Test
    void sendApprovedEmailDoesNothingWhenMailDisabled() {
        setUp();
        AccountApprovalEmailService service = new AccountApprovalEmailService(mailSender, "no-reply@mjav.ca", false);

        service.sendApprovedEmail(user, customer);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendRejectedEmailDoesNothingWhenMailDisabled() {
        setUp();
        AccountApprovalEmailService service = new AccountApprovalEmailService(mailSender, "no-reply@mjav.ca", false);

        service.sendRejectedEmail(user, customer);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendApprovedEmailSendsMessageWhenMailEnabled() {
        setUp();
        AccountApprovalEmailService service = new AccountApprovalEmailService(mailSender, "no-reply@mjav.ca", true);

        service.sendApprovedEmail(user, customer);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertEquals("no-reply@mjav.ca", sentMessage.getFrom());
        assertEquals("buyer@test.com", sentMessage.getTo()[0]);
        assertEquals("Your MJAV account has been approved", sentMessage.getSubject());
        assertTrue(sentMessage.getText().contains("Test Buyer"));
        assertTrue(sentMessage.getText().contains("Test Wholesale Co"));
        assertTrue(sentMessage.getText().contains("approved"));
    }

    @Test
    void sendRejectedEmailSendsMessageWhenMailEnabled() {
        setUp();
        AccountApprovalEmailService service = new AccountApprovalEmailService(mailSender, "no-reply@mjav.ca", true);

        service.sendRejectedEmail(user, customer);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertEquals("no-reply@mjav.ca", sentMessage.getFrom());
        assertEquals("buyer@test.com", sentMessage.getTo()[0]);
        assertEquals("Your MJAV account request was rejected", sentMessage.getSubject());
        assertTrue(sentMessage.getText().contains("Test Buyer"));
        assertTrue(sentMessage.getText().contains("Test Wholesale Co"));
        assertTrue(sentMessage.getText().contains("rejected"));
    }
}
