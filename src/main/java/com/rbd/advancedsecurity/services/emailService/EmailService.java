package com.rbd.advancedsecurity.services.emailService;

public interface EmailService {
    void sendNewAccountEmail(String name ,String to ,String token);
    void sendPasswordResetEmail(String name ,String to ,String token);
}
