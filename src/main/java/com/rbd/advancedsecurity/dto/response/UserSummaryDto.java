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
@Schema(description = "User summary response for listing")
public class UserSummaryDto {

    @Schema(description = "User unique identifier", example = "USR_123456789")
    private String userId;

    @Schema(description = "User's full name", example = "John Doe")
    private String fullName;

    @Schema(description = "User's email address", example = "john.doe@example.com")
    private String email;

    @Schema(description = "User's role name", example = "ADMIN")
    private String roleName;

    @Schema(description = "Account enabled status", example = "true")
    private Boolean enabled;

    @Schema(description = "Account locked status", example = "false")
    private Boolean accountLocked;

    @Schema(description = "MFA enabled status", example = "false")
    private Boolean mfa;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Last login timestamp", example = "2024-01-15 10:30:00")
    private LocalDateTime lastLogin;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Account creation timestamp", example = "2024-01-01 09:00:00")
    private LocalDateTime createdAt;
}