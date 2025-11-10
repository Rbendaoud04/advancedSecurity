package com.rbd.advancedsecurity.services.userDetails;

import com.rbd.advancedsecurity.entities.UserEntity;
import com.rbd.advancedsecurity.repositories.CredentialRepository;
import com.rbd.advancedsecurity.services.userService.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsServiceImp implements UserDetailsService {

    private final UserService accountService;
    private  final CredentialRepository credentialRepository;



    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Load the user by their username from the accountService
        UserEntity appUser = accountService.loadUserByEmail(username);

        if (appUser == null) {
            // If the user is not found, throw an exception
            throw new UsernameNotFoundException("User not found: " + username);
        }

        // Create and return a custom UserDetails object
        return new CustomUserDetails(appUser,credentialRepository);
    }
}