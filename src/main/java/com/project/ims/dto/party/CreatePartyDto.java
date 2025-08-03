package com.project.ims.dto.party;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new party")
public class CreatePartyDto {

    @NotBlank(message = "Party name is required")
    @Size(max = 255, message = "Party name must not exceed 255 characters")
    @Schema(description = "Name of the party", example = "ABC Suppliers Ltd", required = true)
    private String partyName;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    @Schema(description = "Address of the party", example = "123 Business Street, City")
    private String address;

    @Size(max = 15, message = "GSTN must not exceed 15 characters")
    @Schema(description = "GST number of the party", example = "22AAAAA0000A1Z5")
    private String gstn;

    @Size(max = 500, message = "Shipping address must not exceed 500 characters")
    @Schema(description = "Shipping address of the party", example = "456 Warehouse Street, City")
    private String shippingAddress;
}
