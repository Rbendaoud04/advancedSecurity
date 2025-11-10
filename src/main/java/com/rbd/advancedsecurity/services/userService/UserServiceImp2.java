package com.rbd.advancedsecurity.services.userService;

import com.rbd.advancedsecurity.cache.CacheStore;
import com.rbd.advancedsecurity.dto.request.UserRequestDto;
import com.rbd.advancedsecurity.dto.response.UserResponseDto;
import com.rbd.advancedsecurity.entities.ConfirmationEntity;
import com.rbd.advancedsecurity.entities.CredentialEntity;
import com.rbd.advancedsecurity.entities.RoleEntity;
import com.rbd.advancedsecurity.entities.UserEntity;
import com.rbd.advancedsecurity.enumeration.Authority;
import com.rbd.advancedsecurity.enumeration.EventType;
import com.rbd.advancedsecurity.enumeration.LoginType;
import com.rbd.advancedsecurity.event.UserEvent;
import com.rbd.advancedsecurity.exception.ConfirmationNotFoundException;
import com.rbd.advancedsecurity.exception.ResourceNotFoundException;
import com.rbd.advancedsecurity.exception.UserNotFoundException;
import com.rbd.advancedsecurity.mapper.UserMapper;
import com.rbd.advancedsecurity.repositories.ConfirmationRepository;
import com.rbd.advancedsecurity.repositories.CredentialRepository;
import com.rbd.advancedsecurity.repositories.RoleRepository;
import com.rbd.advancedsecurity.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static com.rbd.advancedsecurity.utils.UserUtils.createUserEntity;

@Service
@Transactional(rollbackOn =Exception.class)
@RequiredArgsConstructor
@Slf4j

public class UserServiceImp2 implements UserService {
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CredentialRepository credentialRepository;
    private final ConfirmationRepository confirmationRepository;
    private final PasswordEncoder encoder;
    private final ApplicationEventPublisher publisher;
    private  final UserMapper userMapper;
    private  final CacheStore<String,Integer> cacheStore;

    @Override
    public RoleEntity getRoleName(String name) {
       var role=roleRepository.findByNameIgnoreCase(name);
        return role.orElseThrow(()->new ResourceNotFoundException(String.format("Role with name '%s' not found", name)));
    }

    @Override
    public UserResponseDto createUser(UserRequestDto userRequestDto) {


        UserEntity userEntity = userMapper.toEntity(userRequestDto,roleRepository);
        //userEntity.setRoles(getRoleName(Authority.USER.name()));
        userEntity.setUserId(generateUserId());
        userEntity.setEnabled(false);
        UserEntity userEntity1 = userRepository.save(userEntity);
        CredentialEntity credentialEntity = userMapper.createCredential(userRequestDto.getPassword(),userEntity,encoder);

        //var credentialEntity = new CredentialEntity((UserEntity) userEntity, password);
        credentialRepository.save(credentialEntity);
        var confirmationEntity = new ConfirmationEntity(userEntity);
        confirmationRepository.save(confirmationEntity);
        publisher.publishEvent(new UserEvent(EventType.REGISTRATION, (UserEntity) userEntity, Map.of("key", confirmationEntity.getKey())));
        return userMapper.toResponseDto(userEntity1);
    }

    @Transactional
    @Override
    public void verifyAccountKey(String key) {
        log.info("Attempting to verify confirmation key: {}", key);

        ConfirmationEntity confirmation = getConfirmationByKey(key);
        UserEntity user = confirmation.getUser();

        if (user == null) {
            throw new UserNotFoundException("Associated user not found for confirmation key: " + key);
        }

        user.setEnabled(true);
        userRepository.save(user);

        log.info("User [{}] has been enabled successfully.", user.getEmail());
    }

    @Override
    public UserEntity loadUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException("the user withe this email is not exist :" + email));
    }

    @Override
    public void updateLoginAttempt(String email, LoginType loginType) {
        var user = loadUserByEmail(email); // throws if not found

        switch (loginType) {
            case LOGIN_ATTEMPT -> {
                Integer attempts = cacheStore.getIfPresent(email);

                // If cache expired and user is still locked, unlock them
                if (attempts == null && !user.getAccountNonLocked()) {
                    user.setAccountNonLocked(true);
                    user.setLoginAttempts(0);
                    attempts = 0; // reset attempt counter
                }

                attempts = (attempts == null) ? 1 : attempts + 1;
                user.setLoginAttempts(attempts);
                cacheStore.put(email, attempts);

                if (attempts > MAX_LOGIN_ATTEMPTS) {
                    user.setAccountNonLocked(false);
                    // Optionally: log or notify admin here
                }
            }

            case LOGIN_SUCCESS -> {
                user.setAccountNonLocked(true); // redundant but safe
                user.setLoginAttempts(0);
                user.setLastLogin(LocalDateTime.now());
                cacheStore.invalidate(email); // remove from cache
            }
        }

        userRepository.save(user);
    }


    private ConfirmationEntity getConfirmationByKey(String key) {
        return confirmationRepository.findByKey(key)
                .orElseThrow(() -> new ConfirmationNotFoundException("No confirmation found for key: " + key));
    }

    private UserEntity createNewUser(String firstName,String lastName,String email)
    {
        var role = getRoleName(Authority.USER.name());
        return createUserEntity(firstName,lastName,email,role);
    }
    private String generateUserId() {
        String userId;
        do {
            userId = "USR_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        } while (userRepository.existsByUserId(userId));

        return userId;
    }


}
