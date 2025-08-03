package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.store.CreateStoreDto;
import com.project.ims.dto.store.StoreResponseDto;
import com.project.ims.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stores")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Store Management", description = "APIs for managing stores")
public class StoreController {

    @Autowired
    private StoreService storeService;

    @PostMapping
    @Operation(summary = "Create a new store", description = "Creates a new store record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Store created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<MyApiResponse<StoreResponseDto>> createStore(@Valid @RequestBody CreateStoreDto createStoreDto) {
        StoreResponseDto createdStore = storeService.createStore(createStoreDto);
        MyApiResponse<StoreResponseDto> response = MyApiResponse.success("Store created successfully", createdStore);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get store by ID", description = "Retrieves a store by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Store found"),
        @ApiResponse(responseCode = "404", description = "Store not found")
    })
    public ResponseEntity<MyApiResponse<StoreResponseDto>> getStoreById(
            @Parameter(description = "ID of the store to retrieve", required = true)
            @PathVariable Long id) {
        StoreResponseDto store = storeService.getStoreById(id);
        MyApiResponse<StoreResponseDto> response = MyApiResponse.success(store);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all stores", description = "Retrieves all stores with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stores retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StoreResponseDto>>> getAllStores(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "storeId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for store name, city, or state") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by city") @RequestParam(required = false) String city) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StoreResponseDto> stores;
        if (city != null && !city.trim().isEmpty()) {
            stores = storeService.getStoresByCity(city, pageable);
        } else if (search != null && !search.trim().isEmpty()) {
            stores = storeService.searchStores(search, pageable);
        } else {
            stores = storeService.getAllStores(pageable);
        }

        PagedResponse<StoreResponseDto> pagedResponse = new PagedResponse<>(stores);
        MyApiResponse<PagedResponse<StoreResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update store", description = "Updates an existing store record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Store updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Store not found")
    })
    public ResponseEntity<MyApiResponse<StoreResponseDto>> updateStore(
            @Parameter(description = "ID of the store to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateStoreDto updateStoreDto) {
        StoreResponseDto updatedStore = storeService.updateStore(id, updateStoreDto);
        MyApiResponse<StoreResponseDto> response = MyApiResponse.success("Store updated successfully", updatedStore);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete store", description = "Soft deletes a store record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Store deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Store not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteStore(
            @Parameter(description = "ID of the store to delete", required = true) @PathVariable Long id) {
        storeService.deleteStore(id);
        MyApiResponse<Object> response = MyApiResponse.success("Store deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    // Enhanced Party-Store relationship endpoints
    @GetMapping("/by-party/{partyId}")
    @Operation(summary = "Get stores by party", description = "Retrieves all stores owned by a specific party")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stores retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Party not found")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StoreResponseDto>>> getStoresByParty(
            @Parameter(description = "ID of the party", required = true) @PathVariable Long partyId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("storeName").ascending());
        Page<StoreResponseDto> stores = storeService.getStoresByParty(partyId, pageable);
        PagedResponse<StoreResponseDto> pagedResponse = new PagedResponse<>(stores);
        MyApiResponse<PagedResponse<StoreResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search-with-party")
    @Operation(summary = "Enhanced search stores", description = "Search stores by name, city, or party name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stores retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StoreResponseDto>>> searchStoresIncludingParty(
            @Parameter(description = "Search term") @RequestParam String search,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("storeName").ascending());
        Page<StoreResponseDto> stores = storeService.searchStoresIncludingParty(search, pageable);
        PagedResponse<StoreResponseDto> pagedResponse = new PagedResponse<>(stores);
        MyApiResponse<PagedResponse<StoreResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }
}
