package com.project.ims.dto.logisticsprovidercategory;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Logistics provider category response DTO")
public class LogisticsProviderCategoryResponseDto {

    @Schema(description = "Unique identifier of the logistics provider category", example = "1")
    private Long logisticsProviderCategoryId;

    @Schema(description = "Name of the logistics provider category", example = "Express Delivery")
    private String logisticsProviderCategoryName;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
