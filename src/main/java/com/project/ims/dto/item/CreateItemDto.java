package com.project.ims.dto.item;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new item")
public class CreateItemDto {

    @NotNull(message = "Item group ID is required")
    @Schema(description = "ID of the item group this item belongs to", example = "1", required = true)
    private Long itemGroupId;

    @NotBlank(message = "Item name is required")
    @Size(max = 255, message = "Item name must not exceed 255 characters")
    @Schema(description = "Name of the item", example = "Laptop Computer", required = true)
    private String itemName;

    @Size(max = 100, message = "Model number must not exceed 100 characters")
    @Schema(description = "Model number of the item", example = "Dell-LAT-5520")
    private String modelNo;

    @Schema(description = "Whether this item requires installation", example = "false")
    private Boolean requiresInstallation = false;

    @Schema(description = "Whether this item requires serial number management", example = "true")
    private Boolean requiresSerialNumberManagement = false;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Schema(description = "Description of the item", example = "High-performance business laptop")
    private String description;
}
