package com.project.ims.dto.stockin;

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
@Schema(description = "Stock in response DTO")
public class StockInResponseDto {

    @Schema(description = "Unique identifier of the stock in record", example = "1")
    private Long stockInId;

    @Schema(description = "Item ID", example = "1")
    private Long itemId;

    @Schema(description = "Item name", example = "Laptop Computer")
    private String itemName;

    @Schema(description = "Party ID", example = "1")
    private Long partyId;

    @Schema(description = "Party name", example = "ABC Suppliers Ltd")
    private String partyName;

    @Schema(description = "Warehouse ID", example = "1")
    private Long warehouseId;

    @Schema(description = "Warehouse name", example = "Main Warehouse")
    private String warehouseName;

    @Schema(description = "Stock in category ID", example = "1")
    private Long stockInCategoryId;

    @Schema(description = "Stock in category name", example = "Purchase")
    private String stockInCategoryName;

    @Schema(description = "Date of stock receipt", example = "2024-01-15")
    private LocalDate date;

    @Schema(description = "Opening stock quantity", example = "100.0")
    private BigDecimal opening;

    @Schema(description = "Closing stock quantity", example = "150.0")
    private BigDecimal closing;

    @Schema(description = "Quantity of stock added", example = "50.0")
    private BigDecimal stockAdded;

    @Schema(description = "Remaining stock quantity", example = "150.0")
    private BigDecimal stockRemaining;

    @Schema(description = "Invoice number", example = "INV-2024-001")
    private String invoiceNo;

    @Schema(description = "Additional notes", example = "Good quality items received")
    private String note;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
