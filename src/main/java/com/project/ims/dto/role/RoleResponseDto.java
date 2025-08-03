package com.project.ims.dto.role;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Role response DTO")
public class RoleResponseDto {

    @Schema(description = "Unique identifier of the role", example = "1")
    private Long roleId;

    @Schema(description = "Name of the role", example = "ADMIN")
    private String roleName;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
