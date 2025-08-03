package com.project.ims.dto.stockin;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new stock in record")
public class CreateStockInDto {

    @NotNull(message = "Item ID is required")
    @Schema(description = "ID of the item being received", example = "1", required = true)
    private Long itemId;

    @NotNull(message = "Party ID is required")
    @Schema(description = "ID of the party (supplier) providing the stock", example = "1", required = true)
    private Long partyId;

    @NotNull(message = "Warehouse ID is required")
    @Schema(description = "ID of the warehouse receiving the stock", example = "1", required = true)
    private Long warehouseId;

    @NotNull(message = "Stock in category ID is required")
    @Schema(description = "ID of the stock in category", example = "1", required = true)
    private Long stockInCategoryId;

    @NotNull(message = "Date is required")
    @Schema(description = "Date of stock receipt", example = "2024-01-15", required = true)
    private LocalDate date;

    @Schema(description = "Opening stock quantity", example = "100.0")
    private BigDecimal opening;

    @Schema(description = "Closing stock quantity", example = "150.0")
    private BigDecimal closing;

    @NotNull(message = "Stock added quantity is required")
    @Positive(message = "Stock added must be positive")
    @Schema(description = "Quantity of stock being added", example = "50.0", required = true)
    private BigDecimal stockAdded;

    @Schema(description = "Remaining stock quantity", example = "150.0")
    private BigDecimal stockRemaining;

    @Size(max = 100, message = "Invoice number must not exceed 100 characters")
    @Schema(description = "Invoice number for the stock receipt", example = "INV-2024-001")
    private String invoiceNo;

    @Size(max = 500, message = "Note must not exceed 500 characters")
    @Schema(description = "Additional notes about the stock receipt", example = "Good quality items received")
    private String note;
}
