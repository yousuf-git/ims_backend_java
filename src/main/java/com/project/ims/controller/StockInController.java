package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.stockin.CreateStockInDto;
import com.project.ims.dto.stockin.StockInResponseDto;
import com.project.ims.service.StockInService;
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
@RequestMapping("/api/stock-ins")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Stock In Management", description = "APIs for managing inventory receiving operations")
public class StockInController {

    @Autowired
    private StockInService stockInService;

    @PostMapping
    @Operation(summary = "Create new stock in record", description = "Records inventory receipt with foreign key validation")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Stock in record created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Referenced item, party, warehouse, or category not found")
    })
    public ResponseEntity<MyApiResponse<StockInResponseDto>> createStockIn(@Valid @RequestBody CreateStockInDto createStockInDto) {
        StockInResponseDto createdStockIn = stockInService.createStockIn(createStockInDto);
        MyApiResponse<StockInResponseDto> response = MyApiResponse.success("Stock in record created successfully", createdStockIn);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock in record by ID", description = "Retrieves a stock in record with all related entity details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in record found"),
        @ApiResponse(responseCode = "404", description = "Stock in record not found")
    })
    public ResponseEntity<MyApiResponse<StockInResponseDto>> getStockInById(
            @Parameter(description = "ID of the stock in record to retrieve", required = true)
            @PathVariable Long id) {
        StockInResponseDto stockIn = stockInService.getStockInById(id);
        MyApiResponse<StockInResponseDto> response = MyApiResponse.success(stockIn);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all stock in records", description = "Retrieves all stock in records with pagination and sorting")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockInResponseDto>>> getAllStockIns(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "stockInId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockInResponseDto> stockIns = stockInService.getAllStockIns(pageable);
        PagedResponse<StockInResponseDto> pagedResponse = new PagedResponse<>(stockIns);
        MyApiResponse<PagedResponse<StockInResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-item/{itemId}")
    @Operation(summary = "Get stock in records by item", description = "Retrieves all stock in records for a specific item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockInResponseDto>>> getStockInsByItem(
            @Parameter(description = "ID of the item", required = true) @PathVariable Long itemId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by("date").descending() : Sort.by("date").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockInResponseDto> stockIns = stockInService.getStockInsByItem(itemId, pageable);
        PagedResponse<StockInResponseDto> pagedResponse = new PagedResponse<>(stockIns);
        MyApiResponse<PagedResponse<StockInResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-warehouse/{warehouseId}")
    @Operation(summary = "Get stock in records by warehouse", description = "Retrieves all stock in records for a specific warehouse")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockInResponseDto>>> getStockInsByWarehouse(
            @Parameter(description = "ID of the warehouse", required = true) @PathVariable Long warehouseId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by("date").descending() : Sort.by("date").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockInResponseDto> stockIns = stockInService.getStockInsByWarehouse(warehouseId, pageable);
        PagedResponse<StockInResponseDto> pagedResponse = new PagedResponse<>(stockIns);
        MyApiResponse<PagedResponse<StockInResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update stock in record", description = "Updates an existing stock in record with validation")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in record updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Stock in record or referenced entities not found")
    })
    public ResponseEntity<MyApiResponse<StockInResponseDto>> updateStockIn(
            @Parameter(description = "ID of the stock in record to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateStockInDto updateStockInDto) {
        StockInResponseDto updatedStockIn = stockInService.updateStockIn(id, updateStockInDto);
        MyApiResponse<StockInResponseDto> response = MyApiResponse.success("Stock in record updated successfully", updatedStockIn);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete stock in record", description = "Soft deletes a stock in record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in record deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Stock in record not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteStockIn(
            @Parameter(description = "ID of the stock in record to delete", required = true) @PathVariable Long id) {
        stockInService.deleteStockIn(id);
        MyApiResponse<Object> response = MyApiResponse.success("Stock in record deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    // Enhanced IMS-specific endpoints
    @GetMapping("/by-supplier/{supplierId}")
    @Operation(summary = "Get stock in records by supplier", description = "Retrieves all stock in records from a specific supplier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockInResponseDto>>> getStockInsBySupplier(
            @Parameter(description = "ID of the supplier", required = true) @PathVariable Long supplierId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<StockInResponseDto> stockIns = stockInService.getStockInsBySupplier(supplierId, pageable);
        PagedResponse<StockInResponseDto> pagedResponse = new PagedResponse<>(stockIns);
        MyApiResponse<PagedResponse<StockInResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search stock in records", description = "Search stock in records by invoice number or supplier name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock in records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockInResponseDto>>> searchStockIns(
            @Parameter(description = "Search term") @RequestParam String search,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<StockInResponseDto> stockIns = stockInService.searchStockIns(search, pageable);
        PagedResponse<StockInResponseDto> pagedResponse = new PagedResponse<>(stockIns);
        MyApiResponse<PagedResponse<StockInResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/summary/monthly")
    @Operation(summary = "Get monthly stock in summary", description = "Retrieves monthly summary of stock in operations")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Monthly summary retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<Object>> getMonthlyStockInSummary(
            @Parameter(description = "Number of months to analyze") @RequestParam(defaultValue = "12") int months) {
        Object summary = stockInService.getMonthlyStockInSummary(months);
        MyApiResponse<Object> response = MyApiResponse.success("Monthly summary retrieved successfully", summary);
        return ResponseEntity.ok(response);
    }
}
