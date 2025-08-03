package com.project.ims.dto.itemgroup;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Item group response DTO")
public class ItemGroupResponseDto {

    @Schema(description = "Unique identifier of the item group", example = "1")
    private Long itemGroupId;

    @Schema(description = "Name of the item group", example = "Electronics")
    private String name;

    @Schema(description = "Description of the item group", example = "Electronic items and components")
    private String description;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
