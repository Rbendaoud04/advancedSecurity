package com.rbd.advancedsecurity.mapper;

import com.rbd.advancedsecurity.dto.request.UserRequestDto;
import com.rbd.advancedsecurity.dto.request.UserUpdateDto;
import com.rbd.advancedsecurity.dto.response.UserResponseDto;
import com.rbd.advancedsecurity.dto.response.UserSummaryDto;
import com.rbd.advancedsecurity.dto.response.RoleResponseDto;
import com.rbd.advancedsecurity.entities.CredentialEntity;
import com.rbd.advancedsecurity.entities.UserEntity;
import com.rbd.advancedsecurity.entities.RoleEntity;
import com.rbd.advancedsecurity.repositories.RoleRepository;
import org.mapstruct.*;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

/**
 * MapStruct mapper for UserEntity and related DTOs
 * Provides comprehensive mapping between entity and DTO objects
 *
 * @author Advanced Security Team
 * @version 1.0
 * @since 1.0
 */

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        builder = @Builder(disableBuilder = true) // This disables builder usage
)
public interface UserMapper {

    // ==================== REQUEST TO ENTITY MAPPINGS ====================

    /**
     * Maps UserRequestDto to UserEntity for creation
     * @param userRequestDto the request DTO
     * @return mapped UserEntity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "loginAttempts", constant = "0")
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(
            target = "accountNonExpired",
            expression = "java(userEntity.getAccountNonExpired() != null ? userEntity.getAccountNonExpired() : true)"
    )
    @Mapping(
            target = "accountNonLocked",
            expression = "java(userEntity.getAccountNonLocked() != null ? userEntity.getAccountNonLocked() : true)"
    )

    @Mapping(target = "qrCodeSecret", ignore = true)
    @Mapping(target = "qrCodeImageUri", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "referenceId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    //@Mapping(target = "enabled", expression = "java(userRequestDto.getEnabled())")
    @Mapping(target = "mfa", expression = "java(userRequestDto.getMfa())")
    @Mapping(target = "roles", expression = "java(getRoleByName(userRequestDto.getRoleName(), roleRepository))")

    UserEntity toEntity(UserRequestDto userRequestDto, @Context RoleRepository roleRepository);

    /**
     * Updates existing UserEntity with UserUpdateDto data
     * @param userUpdateDto the update DTO
     * @param userEntity the existing entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "loginAttempts", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "accountNonExpired", ignore = true,expression = "java(userEntity.getAccountNonLocked())")
    @Mapping(target = "accountNonLocked", ignore = true,expression = "java(userEntity.getAccountNonExpired())")
    @Mapping(target = "qrCodeSecret", ignore = true)
    @Mapping(target = "qrCodeImageUri", ignore = true)
    @Mapping(target = "referenceId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "enabled", expression = "java(userEntity.getEnabled())")
    @Mapping(target = "mfa", expression = "java(userEntity.getMfa())")


    void updateEntityFromDto(UserUpdateDto userUpdateDto, @MappingTarget UserEntity userEntity);

    // ==================== ENTITY TO RESPONSE MAPPINGS ====================

    /**
     * Maps UserEntity to UserResponseDto for detailed response
     * @param userEntity the user entity
     * @return mapped UserResponseDto
     */
    @Mapping(target = "role", source = "roles")
    @Mapping(target = "enabled", expression = "java(userEntity.getEnabled())")
    @Mapping(target = "mfa", expression = "java(userEntity.getMfa())")
    @Mapping(target = "accountNonLocked", expression = "java(userEntity.getAccountNonLocked())")
    @Mapping(target = "accountNonExpired", expression = "java(userEntity.getAccountNonExpired())")
    UserResponseDto toResponseDto(UserEntity userEntity);

    /**
     * Maps UserEntity to UserSummaryDto for listing
     * @param userEntity the user entity
     * @return mapped UserSummaryDto
     */
    @Mapping(target = "fullName", expression = "java(getFullName(userEntity))")
    @Mapping(target = "roleName", source = "roles.name")
    @Mapping(target = "accountLocked", expression = "java(!userEntity.getAccountNonLocked())")
    @Mapping(target = "enabled", expression = "java(userEntity.getEnabled())")
    @Mapping(target = "mfa", expression = "java(userEntity.getMfa())")
//    @Mapping(target = "accountNonLocked", expression = "java(userEntity.getAccountNonLocked())")
//    @Mapping(target = "accountNonExpired", expression = "java(userEntity.getAccountNonExpired())")
    UserSummaryDto toSummaryDto(UserEntity userEntity);

    /**
     * Maps RoleEntity to RoleResponseDto
     * @param roleEntity the role entity
     * @return mapped RoleResponseDto
     */
    RoleResponseDto toRoleResponseDto(RoleEntity roleEntity);

    // ==================== COLLECTION MAPPINGS ====================

    /**
     * Maps list of UserEntity to list of UserResponseDto
     * @param users list of user entities
     * @return list of response DTOs
     */
    List<UserResponseDto> toResponseDtoList(List<UserEntity> users);

    /**
     * Maps list of UserEntity to list of UserSummaryDto
     * @param users list of user entities
     * @return list of summary DTOs
     */
    List<UserSummaryDto> toSummaryDtoList(List<UserEntity> users);

    /**
     * Maps Page of UserEntity to Page of UserResponseDto
     * @param users page of user entities
     * @return page of response DTOs
     */
    default Page<UserResponseDto> toResponseDtoPage(Page<UserEntity> users) {
        return users.map(this::toResponseDto);
    }

    /**
     * Maps Page of UserEntity to Page of UserSummaryDto
     * @param users page of user entities
     * @return page of summary DTOs
     */
    default Page<UserSummaryDto> toSummaryDtoPage(Page<UserEntity> users) {
        return users.map(this::toSummaryDto);
    }

    // ==================== HELPER METHODS ====================

    /**
     * Constructs full name from first and last name
     * @param userEntity the user entity
     * @return concatenated full name
     */
    default String getFullName(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }

        String firstName = userEntity.getFirstName();
        String lastName = userEntity.getLastName();

        if (firstName == null && lastName == null) {
            return null;
        }

        if (firstName == null) {
            return lastName;
        }

        if (lastName == null) {
            return firstName;
        }

        return firstName + " " + lastName;
    }

    /**
     * After mapping method to set default values
     * @param userEntity the mapped entity
     * @param userRequestDto the source DTO
     */
    @AfterMapping
    default void setDefaultValues(@MappingTarget UserEntity userEntity, UserRequestDto userRequestDto) {
        if (userEntity.getEnabled() == null) {
            userEntity.setEnabled(true);
        }
        if (userEntity.getMfa() == null) {
            userEntity.setMfa(false);
        }
        if (userEntity.getLoginAttempts() == null) {
            userEntity.setLoginAttempts(0);
        }
    }

    /**
     * Custom mapping for boolean to Boolean conversion
     * @param value primitive boolean
     * @return Boolean object
     */
    default Boolean mapBoolean(boolean value) {
        return Boolean.valueOf(value);
    }

    /**
     * Custom mapping for Boolean to boolean conversion
     * @param value Boolean object
     * @return primitive boolean
     */
    default boolean mapBooleanPrimitive(Boolean value) {
        return value != null ? value.booleanValue() : false;
    }
    /**
    * Custom mapping method to create Credential from password
     * This method will be used by the service layer
     */
    @Named("createCredential")
    default CredentialEntity createCredential(String rawPassword, UserEntity user, PasswordEncoder passwordEncoder) {
        if (rawPassword == null || user == null) {
            return null;
        }

        CredentialEntity credential = new CredentialEntity();
        credential.setUser(user);

        // Generate salt and hash password
//        String salt = generateSalt();
        String passwordHash = passwordEncoder.encode(rawPassword);


        credential.setPassword(passwordHash);


        return credential;
    }

    /**
     * Utility method to generate salt
     */

    default RoleEntity getRoleByName(String roleName, RoleRepository roleRepository) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));
    }

}