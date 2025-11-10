package com.rbd.advancedsecurity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Central configuration for application-wide password encoding.
 * Used by MapStruct mappers and service layers to hash credentials.
 */
@Configuration
public class SecurePasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt with default strength (10). Adjust strength if needed.
        return new BCryptPasswordEncoder();
    }
}
