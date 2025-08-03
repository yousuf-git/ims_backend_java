package com.project.ims.dto.store;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Store response DTO")
public class StoreResponseDto {

    @Schema(description = "Unique identifier of the store", example = "1")
    private Long storeId;

    @Schema(description = "ID of the party that owns this store", example = "1")
    private Long partyId;

    @Schema(description = "Name of the party that owns this store", example = "ABC Corporation")
    private String partyName;

    @Schema(description = "Name of the store", example = "Downtown Store")
    private String storeName;

    @Schema(description = "City where the store is located", example = "New York")
    private String storeCity;

    @Schema(description = "State where the store is located", example = "NY")
    private String storeState;

    @Schema(description = "Full address of the store", example = "123 Main Street, Downtown")
    private String storeAddress;

    @Schema(description = "Postal code of the store", example = "10001")
    private String storePincode;

    @Schema(description = "Name of the store manager", example = "John Doe")
    private String storeManagerName;

    @Schema(description = "Contact number of the store manager", example = "+1234567890")
    private String storeManagerContact;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
