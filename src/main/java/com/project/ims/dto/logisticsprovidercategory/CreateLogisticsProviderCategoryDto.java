package com.project.ims.dto.logisticsprovidercategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new logistics provider category")
public class CreateLogisticsProviderCategoryDto {

    @NotBlank(message = "Logistics provider category name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    @Schema(description = "Name of the logistics provider category", example = "Express Delivery", required = true)
    private String logisticsProviderCategoryName;
}
