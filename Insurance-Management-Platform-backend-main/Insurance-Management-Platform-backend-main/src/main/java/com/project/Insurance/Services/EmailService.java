package com.project.Insurance.Services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(String to, String resetUrl) {
        if (fromEmail == null || fromEmail.isEmpty() || "dummy@example.com".equals(fromEmail)) {
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Insurance Platform - Password Reset");
        message.setText(
                "Click this link to reset your password:\n\n" +
                resetUrl +
                "\n\nThis link expires in 30 minutes."
        );

        mailSender.send(message);
    }
}