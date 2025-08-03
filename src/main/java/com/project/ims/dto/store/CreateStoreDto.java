package com.project.ims.dto.store;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new store")
public class CreateStoreDto {

    @NotNull(message = "Party ID is required")
    @Schema(description = "ID of the party that owns this store", example = "1", required = true)
    private Long partyId;

    @NotBlank(message = "Store name is required")
    @Size(max = 255, message = "Store name must not exceed 255 characters")
    @Schema(description = "Name of the store", example = "Downtown Store", required = true)
    private String storeName;

    @Size(max = 100, message = "Store city must not exceed 100 characters")
    @Schema(description = "City where the store is located", example = "New York")
    private String storeCity;

    @Size(max = 100, message = "Store state must not exceed 100 characters")
    @Schema(description = "State where the store is located", example = "NY")
    private String storeState;

    @Size(max = 500, message = "Store address must not exceed 500 characters")
    @Schema(description = "Full address of the store", example = "123 Main Street, Downtown")
    private String storeAddress;

    @Size(max = 10, message = "Store pincode must not exceed 10 characters")
    @Schema(description = "Postal code of the store", example = "10001")
    private String storePincode;

    @Size(max = 255, message = "Store manager name must not exceed 255 characters")
    @Schema(description = "Name of the store manager", example = "John Doe")
    private String storeManagerName;

    @Size(max = 20, message = "Store manager contact must not exceed 20 characters")
    @Schema(description = "Contact number of the store manager", example = "+1234567890")
    private String storeManagerContact;
}
