package com.project.ims.dto.deliverystatus;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Delivery status response DTO")
public class DeliveryStatusResponseDto {

    @Schema(description = "Unique identifier of the delivery status", example = "1")
    private Long deliveryStatusId;

    @Schema(description = "Name of the delivery status", example = "Delivered")
    private String name;

    @Schema(description = "Description of the delivery status", example = "Items successfully delivered to customer")
    private String description;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
