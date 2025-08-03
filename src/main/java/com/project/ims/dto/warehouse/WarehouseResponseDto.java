package com.project.ims.dto.warehouse;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Warehouse response DTO")
public class WarehouseResponseDto {

    @Schema(description = "Unique identifier of the warehouse", example = "1")
    private Long warehouseId;

    @Schema(description = "Name of the warehouse", example = "Main Warehouse")
    private String name;

    @Schema(description = "Address of the warehouse", example = "123 Industrial Street")
    private String address;

    @Schema(description = "City where the warehouse is located", example = "Mumbai")
    private String city;

    @Schema(description = "State where the warehouse is located", example = "Maharashtra")
    private String state;

    @Schema(description = "Postal code of the warehouse", example = "400001")
    private String pincode;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
