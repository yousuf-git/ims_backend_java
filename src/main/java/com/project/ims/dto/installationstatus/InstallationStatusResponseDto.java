package com.project.ims.dto.installationstatus;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Installation status response DTO")
public class InstallationStatusResponseDto {

    @Schema(description = "Unique identifier of the installation status", example = "1")
    private Long installationStatusId;

    @Schema(description = "Name of the installation status", example = "Installed")
    private String name;

    @Schema(description = "Description of the installation status", example = "Equipment successfully installed at customer site")
    private String description;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
