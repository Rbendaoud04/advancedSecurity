package com.rbd.advancedsecurity.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        // Example: In real app, get from Spring Security context
        return Optional.of("system-user");
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null || !authentication.isAuthenticated()
//                || authentication.getPrincipal().equals("anonymousUser")) {
//            return Optional.empty(); // aucun audit si pas connecté
//        }
//
//        return Optional.of(authentication.getName());

    }
}
