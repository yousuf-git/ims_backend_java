package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.logisticsprovidercategory.CreateLogisticsProviderCategoryDto;
import com.project.ims.dto.logisticsprovidercategory.LogisticsProviderCategoryResponseDto;
import com.project.ims.service.LogisticsProviderCategoryService;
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
@RequestMapping("/api/logistics-provider-categories")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Logistics Provider Category Management", description = "APIs for managing logistics provider categories")
public class LogisticsProviderCategoryController {

    @Autowired
    private LogisticsProviderCategoryService logisticsProviderCategoryService;

    @PostMapping
    @Operation(summary = "Create a new logistics provider category", description = "Creates a new logistics provider category record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Logistics provider category created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Logistics provider category with same name already exists")
    })
    public ResponseEntity<MyApiResponse<LogisticsProviderCategoryResponseDto>> createLogisticsProviderCategory(@Valid @RequestBody CreateLogisticsProviderCategoryDto createLogisticsProviderCategoryDto) {
        LogisticsProviderCategoryResponseDto createdLogisticsProviderCategory = logisticsProviderCategoryService.createLogisticsProviderCategory(createLogisticsProviderCategoryDto);
        MyApiResponse<LogisticsProviderCategoryResponseDto> response = MyApiResponse.success("Logistics provider category created successfully", createdLogisticsProviderCategory);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get logistics provider category by ID", description = "Retrieves a logistics provider category by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logistics provider category found"),
        @ApiResponse(responseCode = "404", description = "Logistics provider category not found")
    })
    public ResponseEntity<MyApiResponse<LogisticsProviderCategoryResponseDto>> getLogisticsProviderCategoryById(
            @Parameter(description = "ID of the logistics provider category to retrieve", required = true)
            @PathVariable Long id) {
        LogisticsProviderCategoryResponseDto logisticsProviderCategory = logisticsProviderCategoryService.getLogisticsProviderCategoryById(id);
        MyApiResponse<LogisticsProviderCategoryResponseDto> response = MyApiResponse.success(logisticsProviderCategory);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all logistics provider categories", description = "Retrieves all logistics provider categories with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logistics provider categories retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<LogisticsProviderCategoryResponseDto>>> getAllLogisticsProviderCategories(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "logisticsProviderCategoryId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for category name") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<LogisticsProviderCategoryResponseDto> logisticsProviderCategories;
        if (search != null && !search.trim().isEmpty()) {
            logisticsProviderCategories = logisticsProviderCategoryService.searchLogisticsProviderCategories(search, pageable);
        } else {
            logisticsProviderCategories = logisticsProviderCategoryService.getAllLogisticsProviderCategories(pageable);
        }

        PagedResponse<LogisticsProviderCategoryResponseDto> pagedResponse = new PagedResponse<>(logisticsProviderCategories);
        MyApiResponse<PagedResponse<LogisticsProviderCategoryResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update logistics provider category", description = "Updates an existing logistics provider category record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logistics provider category updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Logistics provider category not found"),
        @ApiResponse(responseCode = "409", description = "Logistics provider category with same name already exists")
    })
    public ResponseEntity<MyApiResponse<LogisticsProviderCategoryResponseDto>> updateLogisticsProviderCategory(
            @Parameter(description = "ID of the logistics provider category to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateLogisticsProviderCategoryDto updateLogisticsProviderCategoryDto) {
        LogisticsProviderCategoryResponseDto updatedLogisticsProviderCategory = logisticsProviderCategoryService.updateLogisticsProviderCategory(id, updateLogisticsProviderCategoryDto);
        MyApiResponse<LogisticsProviderCategoryResponseDto> response = MyApiResponse.success("Logistics provider category updated successfully", updatedLogisticsProviderCategory);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete logistics provider category", description = "Soft deletes a logistics provider category record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logistics provider category deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Logistics provider category not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteLogisticsProviderCategory(
            @Parameter(description = "ID of the logistics provider category to delete", required = true) @PathVariable Long id) {
        logisticsProviderCategoryService.deleteLogisticsProviderCategory(id);
        MyApiResponse<Object> response = MyApiResponse.success("Logistics provider category deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
