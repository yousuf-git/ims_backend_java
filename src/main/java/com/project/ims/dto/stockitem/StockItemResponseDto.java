package com.project.ims.dto.stockitem;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Stock item response DTO")
public class StockItemResponseDto {

    @Schema(description = "Unique identifier of the stock item", example = "1")
    private Long stockItemId;

    @Schema(description = "Item ID", example = "1")
    private Long itemId;

    @Schema(description = "Item name", example = "Laptop Computer")
    private String itemName;

    @Schema(description = "Serial number of the item", example = "SN123456789")
    private String serialNo;

    @Schema(description = "Stock in ID (when item was received)", example = "1")
    private Long stockInId;

    @Schema(description = "Stock in invoice number", example = "INV-2024-001")
    private String stockInInvoiceNo;

    @Schema(description = "Stock out ID (when item was dispatched)", example = "1")
    private Long stockOutId;

    @Schema(description = "Stock out invoice number", example = "OUT-2024-001")
    private String stockOutInvoiceNo;

    @Schema(description = "Current status of the item", example = "IN_STOCK")
    private String status;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
