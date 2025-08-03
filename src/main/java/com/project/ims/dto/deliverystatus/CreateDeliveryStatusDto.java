package com.project.ims.dto.deliverystatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new delivery status")
public class CreateDeliveryStatusDto {

    @NotBlank(message = "Delivery status name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    @Schema(description = "Name of the delivery status", example = "Delivered", required = true)
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Schema(description = "Description of the delivery status", example = "Items successfully delivered to customer")
    private String description;
}
