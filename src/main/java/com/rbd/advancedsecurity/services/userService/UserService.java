package com.rbd.advancedsecurity.services.userService;

import com.rbd.advancedsecurity.dto.request.UserRequestDto;
import com.rbd.advancedsecurity.dto.response.UserResponseDto;
import com.rbd.advancedsecurity.entities.RoleEntity;
import com.rbd.advancedsecurity.entities.UserEntity;
import com.rbd.advancedsecurity.enumeration.LoginType;

public interface UserService {
    RoleEntity getRoleName(String name);
    UserResponseDto createUser(UserRequestDto userRequestDto);

    void verifyAccountKey(String key);

    UserEntity loadUserByEmail(String email);
    void updateLoginAttempt(String email, LoginType loginType);
}
