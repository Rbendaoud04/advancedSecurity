package com.rbd.advancedsecurity.dto.request;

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
@Schema(description = "User filtering criteria")
public class UserFilterDto {

    @Schema(description = "Filter by role name", example = "ADMIN")
    private String roleName;

    @Schema(description = "Filter by enabled status", example = "true")
    private Boolean enabled;

    @Schema(description = "Filter by MFA status", example = "false")
    private Boolean mfa;

    @Schema(description = "Filter by account locked status", example = "false")
    private Boolean accountLocked;

    @Schema(description = "Search in first name or last name", example = "John")
    private String searchTerm;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Login start date filter", example = "2024-01-01 00:00:00")
    private LocalDateTime loginStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Login end date filter", example = "2024-12-31 23:59:59")
    private LocalDateTime loginEndDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Creation start date filter", example = "2024-01-01 00:00:00")
    private LocalDateTime creationStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Creation end date filter", example = "2024-12-31 23:59:59")
    private LocalDateTime creationEndDate;

    @Schema(description = "Minimum failed login attempts", example = "3")
    private Integer minLoginAttempts;

    @Schema(description = "Filter inactive users (days)", example = "30")
    private Integer inactiveDays;
}