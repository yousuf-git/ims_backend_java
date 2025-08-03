package com.project.ims.dto.itemgroup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new item group")
public class CreateItemGroupDto {

    @NotBlank(message = "Item group name is required")
    @Size(max = 255, message = "Item group name must not exceed 255 characters")
    @Schema(description = "Name of the item group", example = "Electronics", required = true)
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Schema(description = "Description of the item group", example = "Electronic items and components")
    private String description;
}
