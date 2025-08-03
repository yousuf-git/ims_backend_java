package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.stockincategory.CreateStockInCategoryDto;
import com.project.ims.dto.stockincategory.StockInCategoryResponseDto;
import com.project.ims.service.StockInCategoryService;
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
@RequestMapping("/api/stock-in-categories")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Stock In Category Management", description = "APIs for managing stock in categories")
public class StockInCategoryController {

    @Autowired
    private StockInCategoryService stockInCategoryService;

    @PostMapping
    @Operation(summary = "Create a new stock in category", description = "Creates a new stock in category record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Stock in category created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Stock in category with same name already exists")
    })
    public ResponseEntity<MyApiResponse<StockInCategoryResponseDto>> createStockInCategory(@Valid @RequestBody CreateStockInCategoryDto createStockInCategoryDto) {
        StockInCategoryResponseDto createdStockInCategory = stockInCategoryService.createStockInCategory(createStockInCategoryDto);
        MyApiResponse<StockInCategoryResponseDto> response = MyApiResponse.success("Stock in category created successfully", createdStockInCategory);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock in category by ID", description = "Retrieves a stock in category by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in category found"),
        @ApiResponse(responseCode = "404", description = "Stock in category not found")
    })
    public ResponseEntity<MyApiResponse<StockInCategoryResponseDto>> getStockInCategoryById(
            @Parameter(description = "ID of the stock in category to retrieve", required = true)
            @PathVariable Long id) {
        StockInCategoryResponseDto stockInCategory = stockInCategoryService.getStockInCategoryById(id);
        MyApiResponse<StockInCategoryResponseDto> response = MyApiResponse.success(stockInCategory);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all stock in categories", description = "Retrieves all stock in categories with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in categories retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockInCategoryResponseDto>>> getAllStockInCategories(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "stockInCategoryId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for category name") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockInCategoryResponseDto> stockInCategories;
        if (search != null && !search.trim().isEmpty()) {
            stockInCategories = stockInCategoryService.searchStockInCategories(search, pageable);
        } else {
            stockInCategories = stockInCategoryService.getAllStockInCategories(pageable);
        }

        PagedResponse<StockInCategoryResponseDto> pagedResponse = new PagedResponse<>(stockInCategories);
        MyApiResponse<PagedResponse<StockInCategoryResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update stock in category", description = "Updates an existing stock in category record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in category updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Stock in category not found"),
        @ApiResponse(responseCode = "409", description = "Stock in category with same name already exists")
    })
    public ResponseEntity<MyApiResponse<StockInCategoryResponseDto>> updateStockInCategory(
            @Parameter(description = "ID of the stock in category to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateStockInCategoryDto updateStockInCategoryDto) {
        StockInCategoryResponseDto updatedStockInCategory = stockInCategoryService.updateStockInCategory(id, updateStockInCategoryDto);
        MyApiResponse<StockInCategoryResponseDto> response = MyApiResponse.success("Stock in category updated successfully", updatedStockInCategory);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete stock in category", description = "Soft deletes a stock in category record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in category deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Stock in category not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteStockInCategory(
            @Parameter(description = "ID of the stock in category to delete", required = true) @PathVariable Long id) {
        stockInCategoryService.deleteStockInCategory(id);
        MyApiResponse<Object> response = MyApiResponse.success("Stock in category deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
