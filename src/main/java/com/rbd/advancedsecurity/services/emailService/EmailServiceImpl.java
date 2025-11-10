package com.rbd.advancedsecurity.services.emailService;

import com.rbd.advancedsecurity.exception.EmailSendException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import static com.rbd.advancedsecurity.utils.EmailUtils.getEmailMessage;
import static com.rbd.advancedsecurity.utils.EmailUtils.getResetPasswordMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private static final String SUBJECT_NEW_ACCOUNT = "New User Account Verification";
    private static final String SUBJECT_PASSWORD_RESET = "Password Reset Request";

    private final JavaMailSender mailSender;

    @Value("${spring.mail.verify.host}")
    private String host;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    @Async
    public void sendNewAccountEmail(String name, String to, String token) {
        validateEmailInput(name, to, token);
        String content = getEmailMessage(name, host, token);
        sendEmail(to, SUBJECT_NEW_ACCOUNT, content);
    }

    @Override
    @Async
    public void sendPasswordResetEmail(String name, String to, String token) {
        validateEmailInput(name, to, token);
        String content = getResetPasswordMessage(name, host, token);
        sendEmail(to, SUBJECT_PASSWORD_RESET, content);
    }

    private void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = buildEmail(to, subject, text);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
            throw new EmailSendException("Unable to send email to " + to, e);
        }
    }

    private SimpleMailMessage buildEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        return message;
    }

    private void validateEmailInput(String name, String to, String token) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name must not be null or empty");
        if (to == null || !to.contains("@"))
            throw new IllegalArgumentException("Invalid email address: " + to);
        if (token == null || token.trim().isEmpty())
            throw new IllegalArgumentException("Token must not be null or empty");
    }
}
