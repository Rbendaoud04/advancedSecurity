package com.rbd.advancedsecurity.event.listener;

import com.rbd.advancedsecurity.event.UserEvent;
import com.rbd.advancedsecurity.services.emailService.EmailService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEventListener {
    private final EmailService emailService;
    private static final Logger logger = LoggerFactory.getLogger(UserEventListener.class);

    @EventListener
    public void onUserEvent(UserEvent userEvent) {
        if (userEvent == null || userEvent.getEvent() == null || userEvent.getUser() == null || userEvent.getData() == null) {
            logger.error("Invalid UserEvent: event, user, or data is null");
            return;
        }

        Object key = userEvent.getData().get("key");
        if (!(key instanceof String)) {
            logger.error("Invalid or missing key in UserEvent data: {}", key);
            return;
        }
        String keyString = (String) key;

        switch (userEvent.getEvent()) {
            case REGISTRATION -> {
                try {
                    emailService.sendNewAccountEmail(
                            userEvent.getUser().getFirstName(),
                            userEvent.getUser().getEmail(),
                            keyString
                    );
                } catch (Exception e) {
                    logger.error("Failed to send registration email for user {}: {}",
                            userEvent.getUser().getEmail(), e.getMessage());
                }
            }
            case RESETPASSWORD -> {
                try {
                    emailService.sendPasswordResetEmail(
                            userEvent.getUser().getFirstName(),
                            userEvent.getUser().getEmail(),
                            keyString
                    );
                } catch (Exception e) {
                    logger.error("Failed to send password reset email for user {}: {}",
                            userEvent.getUser().getEmail(), e.getMessage());
                }
            }
            default -> logger.warn("Unknown event type: {}", userEvent.getEvent());
        }
    }
}