package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.warehouse.CreateWarehouseDto;
import com.project.ims.dto.warehouse.WarehouseResponseDto;
import com.project.ims.service.WarehouseService;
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
@RequestMapping("/api/warehouses")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Warehouse Management", description = "APIs for managing warehouses")
public class WarehouseController {

    @Autowired
    private WarehouseService warehouseService;

    @PostMapping
    @Operation(summary = "Create a new warehouse", description = "Creates a new warehouse record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Warehouse created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<MyApiResponse<WarehouseResponseDto>> createWarehouse(@Valid @RequestBody CreateWarehouseDto createWarehouseDto) {
        WarehouseResponseDto createdWarehouse = warehouseService.createWarehouse(createWarehouseDto);
        MyApiResponse<WarehouseResponseDto> response = MyApiResponse.success("Warehouse created successfully", createdWarehouse);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get warehouse by ID", description = "Retrieves a warehouse by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Warehouse found"),
        @ApiResponse(responseCode = "404", description = "Warehouse not found")
    })
    public ResponseEntity<MyApiResponse<WarehouseResponseDto>> getWarehouseById(
            @Parameter(description = "ID of the warehouse to retrieve", required = true)
            @PathVariable Long id) {
        WarehouseResponseDto warehouse = warehouseService.getWarehouseById(id);
        MyApiResponse<WarehouseResponseDto> response = MyApiResponse.success(warehouse);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all warehouses", description = "Retrieves all warehouses with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Warehouses retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<WarehouseResponseDto>>> getAllWarehouses(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "warehouseId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for warehouse name, city, or state") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<WarehouseResponseDto> warehouses;
        if (search != null && !search.trim().isEmpty()) {
            warehouses = warehouseService.searchWarehouses(search, pageable);
        } else {
            warehouses = warehouseService.getAllWarehouses(pageable);
        }

        PagedResponse<WarehouseResponseDto> pagedResponse = new PagedResponse<>(warehouses);
        MyApiResponse<PagedResponse<WarehouseResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update warehouse", description = "Updates an existing warehouse record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Warehouse updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Warehouse not found")
    })
    public ResponseEntity<MyApiResponse<WarehouseResponseDto>> updateWarehouse(
            @Parameter(description = "ID of the warehouse to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateWarehouseDto updateWarehouseDto) {
        WarehouseResponseDto updatedWarehouse = warehouseService.updateWarehouse(id, updateWarehouseDto);
        MyApiResponse<WarehouseResponseDto> response = MyApiResponse.success("Warehouse updated successfully", updatedWarehouse);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete warehouse", description = "Soft deletes a warehouse record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Warehouse deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Warehouse not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteWarehouse(
            @Parameter(description = "ID of the warehouse to delete", required = true) @PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        MyApiResponse<Object> response = MyApiResponse.success("Warehouse deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
