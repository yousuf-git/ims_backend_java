package com.project.ims.dto.item;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Item response DTO")
public class ItemResponseDto {

    @Schema(description = "Unique identifier of the item", example = "1")
    private Long itemId;

    @Schema(description = "ID of the item group", example = "1")
    private Long itemGroupId;

    @Schema(description = "Name of the item group", example = "Electronics")
    private String itemGroupName;

    @Schema(description = "Name of the item", example = "Laptop Computer")
    private String itemName;

    @Schema(description = "Model number of the item", example = "Dell-LAT-5520")
    private String modelNo;

    @Schema(description = "Whether this item requires installation", example = "false")
    private Boolean requiresInstallation;

    @Schema(description = "Whether this item requires serial number management", example = "true")
    private Boolean requiresSerialNumberManagement;

    @Schema(description = "Description of the item", example = "High-performance business laptop")
    private String description;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
