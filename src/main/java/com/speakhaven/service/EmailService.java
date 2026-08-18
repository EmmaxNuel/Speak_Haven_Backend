package com.speakhaven.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Single place that sends email. When no SMTP host is configured (local dev)
 * the message is only logged, so account creation and payments never fail
 * because mail is unavailable.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.mail.from:noreply@speakhaven.local}")
    private String from;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    @Async
    public void sendEmail(String to, String subject, String body) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (!mailEnabled || mailSender == null) {
            log.info("[mail-disabled] to={} subject={} body={}", to, subject, body);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        try {
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (RuntimeException ex) {
            log.warn("Failed to send email to {}: {}", to, ex.getMessage());
        }
    }

    public void sendLoginCredentials(String to, String userId, String temporaryPassword, String role) {
        sendEmail(to, "Your SpeakHaven login credentials",
                "Hello,\n\nYour " + role.toLowerCase() + " account has been created.\n"
                        + "Login ID: " + userId + "\n"
                        + "Temporary password: " + temporaryPassword + "\n\n"
                        + "Please log in and change your password at the first opportunity.\n\nSpeakHaven");
    }

    public void sendPaymentReceipt(String to, String studentName, String term,
                                   Float amount, java.time.LocalDate date, Float balance) {
        sendEmail(to, "Payment receipt - SpeakHaven",
                "Hello,\n\nWe received a payment of " + amount + " for " + studentName
                        + " (" + term + ") on " + date + ".\n"
                        + "Outstanding balance: " + balance + "\n\nThank you.\nSpeakHaven");
    }
}