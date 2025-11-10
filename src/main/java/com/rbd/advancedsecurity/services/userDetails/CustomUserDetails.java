package com.rbd.advancedsecurity.services.userDetails;

import com.rbd.advancedsecurity.entities.CredentialEntity;
import com.rbd.advancedsecurity.entities.UserEntity;
import com.rbd.advancedsecurity.repositories.CredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {


    private final UserEntity userEntity;
    private  final CredentialRepository credentialRepository;

//    public CustomUserDetails(UserEntity userEntity) {
//        this.userEntity = userEntity;
//    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority(userEntity.getRoles().getName()));

    }

    @Override
    public String getPassword() {
        Optional<CredentialEntity> credentialEntity= credentialRepository.findByUser(userEntity);


        return credentialEntity.get().getPassword();
    }

    @Override
    public String getUsername() {
        return userEntity.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return userEntity.getAccountNonExpired(); // You can customize this based on your requirements
    }

    @Override
    public boolean isAccountNonLocked() {
        return userEntity.getAccountNonLocked(); // You can customize this based on your requirements
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // You can customize this based on your requirements
    }

    @Override
    public boolean isEnabled() {
        return userEntity.getEnabled(); // Use the `active` field from UserEntity
    }
}