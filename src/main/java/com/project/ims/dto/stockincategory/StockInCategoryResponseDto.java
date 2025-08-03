package com.project.ims.dto.stockincategory;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Stock in category response DTO")
public class StockInCategoryResponseDto {

    @Schema(description = "Unique identifier of the stock in category", example = "1")
    private Long stockInCategoryId;

    @Schema(description = "Name of the stock in category", example = "Purchase")
    private String name;

    @Schema(description = "Description of the stock in category", example = "Items received from purchase orders")
    private String description;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
