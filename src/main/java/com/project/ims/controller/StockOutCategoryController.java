package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.stockoutcategory.CreateStockOutCategoryDto;
import com.project.ims.dto.stockoutcategory.StockOutCategoryResponseDto;
import com.project.ims.service.StockOutCategoryService;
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
@RequestMapping("/api/stock-out-categories")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Stock Out Category Management", description = "APIs for managing stock out categories")
public class StockOutCategoryController {

    @Autowired
    private StockOutCategoryService stockOutCategoryService;

    @PostMapping
    @Operation(summary = "Create a new stock out category", description = "Creates a new stock out category record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Stock out category created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Stock out category with same name already exists")
    })
    public ResponseEntity<MyApiResponse<StockOutCategoryResponseDto>> createStockOutCategory(@Valid @RequestBody CreateStockOutCategoryDto createStockOutCategoryDto) {
        StockOutCategoryResponseDto createdStockOutCategory = stockOutCategoryService.createStockOutCategory(createStockOutCategoryDto);
        MyApiResponse<StockOutCategoryResponseDto> response = MyApiResponse.success("Stock out category created successfully", createdStockOutCategory);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock out category by ID", description = "Retrieves a stock out category by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out category found"),
        @ApiResponse(responseCode = "404", description = "Stock out category not found")
    })
    public ResponseEntity<MyApiResponse<StockOutCategoryResponseDto>> getStockOutCategoryById(
            @Parameter(description = "ID of the stock out category to retrieve", required = true)
            @PathVariable Long id) {
        StockOutCategoryResponseDto stockOutCategory = stockOutCategoryService.getStockOutCategoryById(id);
        MyApiResponse<StockOutCategoryResponseDto> response = MyApiResponse.success(stockOutCategory);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all stock out categories", description = "Retrieves all stock out categories with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out categories retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockOutCategoryResponseDto>>> getAllStockOutCategories(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "stockOutCategoryId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for category name") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockOutCategoryResponseDto> stockOutCategories;
        if (search != null && !search.trim().isEmpty()) {
            stockOutCategories = stockOutCategoryService.searchStockOutCategories(search, pageable);
        } else {
            stockOutCategories = stockOutCategoryService.getAllStockOutCategories(pageable);
        }

        PagedResponse<StockOutCategoryResponseDto> pagedResponse = new PagedResponse<>(stockOutCategories);
        MyApiResponse<PagedResponse<StockOutCategoryResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update stock out category", description = "Updates an existing stock out category record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out category updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Stock out category not found"),
        @ApiResponse(responseCode = "409", description = "Stock out category with same name already exists")
    })
    public ResponseEntity<MyApiResponse<StockOutCategoryResponseDto>> updateStockOutCategory(
            @Parameter(description = "ID of the stock out category to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateStockOutCategoryDto updateStockOutCategoryDto) {
        StockOutCategoryResponseDto updatedStockOutCategory = stockOutCategoryService.updateStockOutCategory(id, updateStockOutCategoryDto);
        MyApiResponse<StockOutCategoryResponseDto> response = MyApiResponse.success("Stock out category updated successfully", updatedStockOutCategory);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete stock out category", description = "Soft deletes a stock out category record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out category deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Stock out category not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteStockOutCategory(
            @Parameter(description = "ID of the stock out category to delete", required = true) @PathVariable Long id) {
        stockOutCategoryService.deleteStockOutCategory(id);
        MyApiResponse<Object> response = MyApiResponse.success("Stock out category deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
