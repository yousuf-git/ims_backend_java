package com.project.ims.dto.stockout;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Stock out response DTO")
public class StockOutResponseDto {

    @Schema(description = "Unique identifier of the stock out record", example = "1")
    private Long stockOutId;

    @Schema(description = "Item ID", example = "1")
    private Long itemId;

    @Schema(description = "Item name", example = "Laptop Computer")
    private String itemName;

    @Schema(description = "Party ID", example = "1")
    private Long partyId;

    @Schema(description = "Party name", example = "XYZ Customer Ltd")
    private String partyName;

    @Schema(description = "Warehouse ID", example = "1")
    private Long warehouseId;

    @Schema(description = "Warehouse name", example = "Main Warehouse")
    private String warehouseName;

    @Schema(description = "Stock out category ID", example = "1")
    private Long stockOutCategoryId;

    @Schema(description = "Stock out category name", example = "Sales")
    private String stockOutCategoryName;

    @Schema(description = "Delivery status ID", example = "1")
    private Long deliveryStatusId;

    @Schema(description = "Delivery status name", example = "Delivered")
    private String deliveryStatusName;

    @Schema(description = "Installation status ID", example = "1")
    private Long installationStatusId;

    @Schema(description = "Installation status name", example = "Installed")
    private String installationStatusName;

    @Schema(description = "Store ID", example = "1")
    private Long storeId;

    @Schema(description = "Store name", example = "Downtown Store")
    private String storeName;

    @Schema(description = "Logistics provider category ID", example = "1")
    private Long logisticsProviderCategoryId;

    @Schema(description = "Logistics provider category name", example = "Express Delivery")
    private String logisticsProviderCategoryName;

    @Schema(description = "Date of stock dispatch", example = "2024-01-15")
    private LocalDate date;

    @Schema(description = "Invoice number", example = "OUT-2024-001")
    private String invoiceNo;

    @Schema(description = "Quantity dispatched", example = "25.0")
    private BigDecimal quantity;

    @Schema(description = "Additional notes", example = "Urgent delivery required")
    private String note;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
