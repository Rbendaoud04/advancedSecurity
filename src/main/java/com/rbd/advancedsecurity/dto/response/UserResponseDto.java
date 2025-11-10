package com.rbd.advancedsecurity.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "User response")
public class UserResponseDto {

    @Schema(description = "User unique identifier", example = "USR_123456789")
    private String userId;

    @Schema(description = "User's first name", example = "John")
    private String firstName;

    @Schema(description = "User's last name", example = "Doe")
    private String lastName;

    @Schema(description = "User's email address", example = "john.doe@example.com")
    private String email;

    @Schema(description = "User's phone number", example = "+1234567890")
    private String phone;

    @Schema(description = "User's biography", example = "Software developer")
    private String bio;

    @Schema(description = "User's profile image URL")
    private String imageUrl;

    @Schema(description = "Number of failed login attempts", example = "0")
    private Integer loginAttempts;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Last login timestamp", example = "2024-01-15 10:30:00")
    private LocalDateTime lastLogin;

    @Schema(description = "Account non-expired status", example = "true")
    private Boolean accountNonExpired;

    @Schema(description = "Account non-locked status", example = "true")
    private Boolean accountNonLocked;

    @Schema(description = "Account enabled status", example = "true")
    private Boolean enabled;

    @Schema(description = "MFA enabled status", example = "false")
    private Boolean mfa;

    @Schema(description = "User's role information")
    private RoleResponseDto role;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Account creation timestamp", example = "2024-01-01 09:00:00")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Last update timestamp", example = "2024-01-15 10:30:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Created by user", example = "admin")
    private String createdBy;

    @Schema(description = "Last updated by user", example = "admin")
    private String updatedBy;
}