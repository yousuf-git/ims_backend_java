package com.project.ims.dto.stockitem;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new stock item with serial number")
public class CreateStockItemDto {

    @NotNull(message = "Item ID is required")
    @Schema(description = "ID of the item", example = "1", required = true)
    private Long itemId;

    @Size(max = 100, message = "Serial number must not exceed 100 characters")
    @Schema(description = "Serial number of the item", example = "SN123456789")
    private String serialNo;

    @Schema(description = "ID of the stock in record (when item is received)", example = "1")
    private Long stockInId;

    @Schema(description = "ID of the stock out record (when item is dispatched)", example = "1")
    private Long stockOutId;
}
