package com.rbd.advancedsecurity.security;

import com.rbd.advancedsecurity.services.userDetails.CustomUserDetails;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import java.util.Collection;

public class ApiAuthentication extends AbstractAuthenticationToken {
    private static final String PASSWORD_PROTECTED = "[PASSWORD PROTECTED]";
    private static final String EMAIL_PROTECTED = "[EMAIL PROTECTED]";

    private UserDetails userDetails;
    private String email;
    private String password;
    private  WebAuthenticationDetails details;
    private final boolean authenticated;

    // Private constructor for unauthenticated tokens
    private ApiAuthentication(String email, String password) {
        super(AuthorityUtils.NO_AUTHORITIES);
        this.email = email;
        this.password = password;
        this.authenticated = false;
    }

    // Private constructor for authenticated tokens
    private ApiAuthentication(UserDetails userDetails, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.userDetails = userDetails;
        this.authenticated = true;
        // Clear sensitive data for authenticated tokens
        this.email = EMAIL_PROTECTED;
        this.password = PASSWORD_PROTECTED;
    }

    public static ApiAuthentication unauthenticated(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return new ApiAuthentication(email, password);
    }

    public static ApiAuthentication authenticated(UserDetails userDetails, Collection<? extends GrantedAuthority> authorities) {
        if (userDetails == null) {
            throw new IllegalArgumentException("UserDetails cannot be null");
        }
        return new ApiAuthentication(userDetails, authorities);
    }

    @Override
    public String getCredentials() {
        return authenticated ? PASSWORD_PROTECTED : password;
    }

    @Override
    public UserDetails getPrincipal() {
        return userDetails;
    }
    public WebAuthenticationDetails getDetails() {
        return this.details;
    }

    public void setDetails(WebAuthenticationDetails details) {
        this.details = details;
    }

    @Override
    public String getName() {
        return authenticated && userDetails != null ? userDetails.getUsername() : email;
    }

    @Override
    public void setAuthenticated(boolean authenticated) {
        throw new IllegalArgumentException("Cannot set this token to trusted - use constructor which takes a GrantedAuthority list instead");
    }

    @Override
    public boolean isAuthenticated() {
        return authenticated;
    }

    // Getter for email (useful for unauthenticated tokens)
    public String getEmail() {
        return authenticated ? EMAIL_PROTECTED : email;
    }

    // Clear sensitive credentials from memory
    @Override
    public void eraseCredentials() {
        this.password = null;
        if (!authenticated) {
            this.email = EMAIL_PROTECTED;
        }
    }

    // Utility method to get the raw password (only for authentication process)
    public String getPassword() {
        return authenticated ? null : password;
    }

    @Override
    public String toString() {
        return "ApiAuthentication{" +
                "authenticated=" + authenticated +
                ", email='" + (authenticated ? EMAIL_PROTECTED : email) + '\'' +
                ", authorities=" + getAuthorities() +
                '}';
    }
}