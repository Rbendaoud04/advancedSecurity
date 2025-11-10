package com.rbd.advancedsecurity.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "User creation/update request")
public class UserRequestDto {

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "First name must contain only letters and spaces")
    @Schema(description = "User's first name", example = "John")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Last name must contain only letters and spaces")
    @Schema(description = "User's last name", example = "Doe")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    @Schema(description = "User's email address", example = "john.doe@example.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character")
    @Schema(description = "User's password", example = "SecurePass123!")
    private String password;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid")
    @Schema(description = "User's phone number", example = "+1234567890")
    private String phone;

    @Size(max = 500, message = "Bio must not exceed 500 characters")
    @Schema(description = "User's biography", example = "Software developer with 5 years of experience")
    private String bio;

    @NotBlank(message = "Role name is required")
    @Pattern(
            regexp = "^(ROLE_USER|ROLE_ADMIN|ROLE_SUPER_ADMIN|ROLE_MANAGER)$",
            message = "Role name must be one of: ROLE_USER, ROLE_ADMIN, ROLE_SUPER_ADMIN, ROLE_MANAGER"
    )
    @Schema(description = "Role name", example = "ROLE_USER")
    private String roleName;

    @Schema(description = "Account enabled status", example = "false")
    private Boolean enabled = false;

    @Schema(description = "MFA enabled status", example = "false")
    private Boolean mfa = false;
}