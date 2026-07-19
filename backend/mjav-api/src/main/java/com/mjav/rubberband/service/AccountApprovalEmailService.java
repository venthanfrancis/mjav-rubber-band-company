package com.mjav.rubberband.service;

import com.mjav.rubberband.entity.Customer;
import com.mjav.rubberband.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class AccountApprovalEmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AccountApprovalEmailService.class);

    private final JavaMailSender mailSender;
    private final String mailFrom;
    private final boolean mailEnabled;

    public AccountApprovalEmailService(
            JavaMailSender mailSender,
            @Value("${mjav.mail.from:no-reply@mjav.ca}") String mailFrom,
            @Value("${mjav.mail.enabled:false}") boolean mailEnabled) {
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
        this.mailEnabled = mailEnabled;
    }

    public void sendApprovedEmail(User user, Customer customer) {
        String subject = "Your MJAV account has been approved";
        String body = """
                Hello %s,

                Your MJAV wholesale portal account for %s has been approved.
                You can now sign in and view your quotations, orders, invoices, and support messages.

                Thank you,
                MJAV Rubber Band Manufacture
                """.formatted(user.getFullName(), customer.getCompanyName());

        sendAccountEmail(user, subject, body);
    }

    public void sendRejectedEmail(User user, Customer customer) {
        String subject = "Your MJAV account request was rejected";
        String body = """
                Hello %s,

                Your MJAV wholesale portal account request for %s was rejected.
                Please contact the administrator if you need more information.

                Thank you,
                MJAV Rubber Band Manufacture
                """.formatted(user.getFullName(), customer.getCompanyName());

        sendAccountEmail(user, subject, body);
    }

    private void sendAccountEmail(User user, String subject, String body) {
        if (!mailEnabled) {
            LOGGER.info("Account approval email is disabled. Email to {}: {}", user.getEmail(), subject);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(user.getEmail());
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
}
