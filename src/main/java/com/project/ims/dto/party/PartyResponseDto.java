package com.project.ims.dto.party;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Party response DTO")
public class PartyResponseDto {

    @Schema(description = "Unique identifier of the party", example = "1")
    private Long partyId;

    @Schema(description = "Name of the party", example = "ABC Suppliers Ltd")
    private String partyName;

    @Schema(description = "Address of the party", example = "123 Business Street, City")
    private String address;

    @Schema(description = "GST number of the party", example = "22AAAAA0000A1Z5")
    private String gstn;

    @Schema(description = "Shipping address of the party", example = "456 Warehouse Street, City")
    private String shippingAddress;

    @Schema(description = "List of stores owned by this party")
    private List<StoreInfo> stores = new ArrayList<>();

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Basic store information")
    public static class StoreInfo {
        @Schema(description = "Store ID", example = "1")
        private Long storeId;

        @Schema(description = "Store name", example = "Downtown Store")
        private String storeName;

        @Schema(description = "Store city", example = "New York")
        private String storeCity;

        @Schema(description = "Store state", example = "NY")
        private String storeState;
    }
}
