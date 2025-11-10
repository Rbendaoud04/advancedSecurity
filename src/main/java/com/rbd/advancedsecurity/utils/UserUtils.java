package com.rbd.advancedsecurity.utils;


import com.rbd.advancedsecurity.entities.RoleEntity;
import com.rbd.advancedsecurity.entities.UserEntity;

import java.util.UUID;

import static java.time.LocalDateTime.now;
import static org.apache.logging.log4j.util.Strings.EMPTY;


public class UserUtils {
    public static UserEntity createUserEntity(String firstName, String lastName, String email , RoleEntity role)
    {
        return UserEntity.builder()
                .userId(UUID.randomUUID().toString())
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .lastLogin(now())
                .accountNonExpired(true)
                .accountNonLocked(true)
                .enabled(false)
                .loginAttempts(0)
                .qrCodeSecret(EMPTY)
                .phone(EMPTY)
                .bio(EMPTY)
                .imageUrl("https://img.icons8.com/?size=100&id=7820&format=png&color=000000")
                .roles(role)
                .build();

    }
}
