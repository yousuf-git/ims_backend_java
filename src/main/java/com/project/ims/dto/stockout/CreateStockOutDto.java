package com.project.ims.dto.stockout;

import jakarta.validation.constraints.NotNull;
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
@Schema(description = "DTO for creating a new stock out record")
public class CreateStockOutDto {

    @NotNull(message = "Item ID is required")
    @Schema(description = "ID of the item being dispatched", example = "1", required = true)
    private Long itemId;

    @NotNull(message = "Party ID is required")
    @Schema(description = "ID of the party (customer) receiving the stock", example = "1", required = true)
    private Long partyId;

    @NotNull(message = "Warehouse ID is required")
    @Schema(description = "ID of the warehouse dispatching the stock", example = "1", required = true)
    private Long warehouseId;

    @NotNull(message = "Stock out category ID is required")
    @Schema(description = "ID of the stock out category", example = "1", required = true)
    private Long stockOutCategoryId;

    @Schema(description = "ID of the delivery status", example = "1")
    private Long deliveryStatusId;

    @Schema(description = "ID of the installation status", example = "1")
    private Long installationStatusId;

    @Schema(description = "ID of the destination store", example = "1")
    private Long storeId;

    @Schema(description = "ID of the logistics provider category", example = "1")
    private Long logisticsProviderCategoryId;

    @NotNull(message = "Date is required")
    @Schema(description = "Date of stock dispatch", example = "2024-01-15", required = true)
    private LocalDate date;

    @Size(max = 100, message = "Invoice number must not exceed 100 characters")
    @Schema(description = "Invoice number for the stock dispatch", example = "OUT-2024-001")
    private String invoiceNo;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    @Schema(description = "Quantity of stock being dispatched", example = "25.0", required = true)
    private BigDecimal quantity;

    @Size(max = 500, message = "Note must not exceed 500 characters")
    @Schema(description = "Additional notes about the stock dispatch", example = "Urgent delivery required")
    private String note;
}
