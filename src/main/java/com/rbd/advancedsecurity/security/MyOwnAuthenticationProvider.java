package com.rbd.advancedsecurity.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MyOwnAuthenticationProvider implements AuthenticationProvider {
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    //private final Us
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        ApiAuthentication apiAuthentication = (ApiAuthentication) authentication;
        String email =  apiAuthentication.getEmail();
        String password =  apiAuthentication.getPassword();
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        if (!userDetails.isEnabled()) {
            throw new DisabledException("User account is disabled");
        }

        if (!userDetails.isAccountNonLocked()) {
            throw new LockedException("User account is locked");
        }

        if (!userDetails.isAccountNonExpired()) {
            throw new AccountExpiredException("User account is expired");
        }

        if (!userDetails.isCredentialsNonExpired()) {
            throw new CredentialsExpiredException("User credentials have expired");
        }

//        if (!passwordEncoder.matches(rawPassword, userDetails.getPassword())) {
//
//        }
        if(passwordEncoder.matches(password, userDetails.getPassword()))
        {
            //log.info("yeeep the pwd matches");
            return  ApiAuthentication.authenticated(userDetails,userDetails.getAuthorities());
        }
        else
        {
            throw new BadCredentialsException("Invalid username or password");
        }

        //return UsernamePasswordAuthenticationToken.unauthenticated(userDetails,password);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return ApiAuthentication.class.isAssignableFrom(authentication);
    }
}








