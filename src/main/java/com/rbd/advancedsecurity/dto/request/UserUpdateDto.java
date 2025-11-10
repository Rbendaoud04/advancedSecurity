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
@Schema(description = "User update request")
public class UserUpdateDto {

    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "First name must contain only letters and spaces")
    @Schema(description = "User's first name", example = "John")
    private String firstName;

    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Last name must contain only letters and spaces")
    @Schema(description = "User's last name", example = "Doe")
    private String lastName;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid")
    @Schema(description = "User's phone number", example = "+1234567890")
    private String phone;

    @Size(max = 500, message = "Bio must not exceed 500 characters")
    @Schema(description = "User's biography", example = "Software developer with 5 years of experience")
    private String bio;

    @Schema(description = "Image URL", example = "https://example.com/avatar.jpg")
    private String imageUrl;

    @NotBlank(message = "Role name is required")
    @Pattern(
            regexp = "^(ROLE_USER|ROLE_ADMIN|ROLE_SUPER_ADMIN|ROLE_MANAGER)$",
            message = "Role name must be one of: ROLE_USER, ROLE_ADMIN, ROLE_SUPER_ADMIN, ROLE_MANAGER"
    )
    @Schema(description = "Role name", example = "ROLE_USER")
    private String roleName;

    @Schema(description = "Account enabled status", example = "true")
    private Boolean enabled;

    @Schema(description = "MFA enabled status", example = "false")
    private Boolean mfa;
}