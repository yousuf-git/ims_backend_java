package com.project.ims.dto.stockoutcategory;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Stock out category response DTO")
public class StockOutCategoryResponseDto {

    @Schema(description = "Unique identifier of the stock out category", example = "1")
    private Long stockOutCategoryId;

    @Schema(description = "Name of the stock out category", example = "Sales")
    private String name;

    @Schema(description = "Description of the stock out category", example = "Items dispatched for sales")
    private String description;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
