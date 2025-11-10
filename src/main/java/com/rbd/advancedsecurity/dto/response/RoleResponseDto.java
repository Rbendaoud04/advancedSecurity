package com.rbd.advancedsecurity.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Role information")
public class RoleResponseDto {

    @Schema(description = "Role identifier", example = "1")
    private Long id;

    @Schema(description = "Role name", example = "ADMIN")
    private String name;

    @Schema(description = "Role description", example = "Administrator role with full access")
    private String description;

    @Schema(description = "Role authorities", example = "READ,WRITE,DELETE")
    private String authorities;
}