package com.scanaura.notification.service;

import com.scanaura.business.entity.Business;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OwnerNotificationService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromAddress;

    public void notifyOwner(Business business, String subject, String message) {
        if (business == null) return;
        String recipient = business.getEmail();
        if (recipient == null || recipient.isBlank()) {
            recipient = business.getOwner() == null ? null : business.getOwner().getEmail();
        }
        if (recipient == null || recipient.isBlank() || fromAddress == null || fromAddress.isBlank()) return;
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromAddress);
            mail.setTo(recipient.trim());
            mail.setSubject(subject);
            mail.setText(message);
            mailSender.send(mail);
        } catch (RuntimeException ignored) {
            // Notification delivery must never roll back a booking or order.
        }
    }
}
