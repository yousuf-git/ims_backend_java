package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.stockout.CreateStockOutDto;
import com.project.ims.dto.stockout.StockOutResponseDto;
import com.project.ims.service.StockOutService;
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
@RequestMapping("/api/stock-outs")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Stock Out Management", description = "APIs for managing inventory dispatching operations")
public class StockOutController {

    @Autowired
    private StockOutService stockOutService;

    @PostMapping
    @Operation(summary = "Create new stock out record", description = "Records inventory dispatch with comprehensive foreign key validation")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Stock out record created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Referenced entities not found")
    })
    public ResponseEntity<MyApiResponse<StockOutResponseDto>> createStockOut(@Valid @RequestBody CreateStockOutDto createStockOutDto) {
        StockOutResponseDto createdStockOut = stockOutService.createStockOut(createStockOutDto);
        MyApiResponse<StockOutResponseDto> response = MyApiResponse.success("Stock out record created successfully", createdStockOut);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock out record by ID", description = "Retrieves a stock out record with all related entity details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out record found"),
        @ApiResponse(responseCode = "404", description = "Stock out record not found")
    })
    public ResponseEntity<MyApiResponse<StockOutResponseDto>> getStockOutById(
            @Parameter(description = "ID of the stock out record to retrieve", required = true)
            @PathVariable Long id) {
        StockOutResponseDto stockOut = stockOutService.getStockOutById(id);
        MyApiResponse<StockOutResponseDto> response = MyApiResponse.success(stockOut);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all stock out records", description = "Retrieves all stock out records with pagination and sorting")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockOutResponseDto>>> getAllStockOuts(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "stockOutId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockOutResponseDto> stockOuts = stockOutService.getAllStockOuts(pageable);
        PagedResponse<StockOutResponseDto> pagedResponse = new PagedResponse<>(stockOuts);
        MyApiResponse<PagedResponse<StockOutResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-item/{itemId}")
    @Operation(summary = "Get stock out records by item", description = "Retrieves all stock out records for a specific item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockOutResponseDto>>> getStockOutsByItem(
            @Parameter(description = "ID of the item", required = true) @PathVariable Long itemId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by("date").descending() : Sort.by("date").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockOutResponseDto> stockOuts = stockOutService.getStockOutsByItem(itemId, pageable);
        PagedResponse<StockOutResponseDto> pagedResponse = new PagedResponse<>(stockOuts);
        MyApiResponse<PagedResponse<StockOutResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-warehouse/{warehouseId}")
    @Operation(summary = "Get stock out records by warehouse", description = "Retrieves all stock out records for a specific warehouse")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockOutResponseDto>>> getStockOutsByWarehouse(
            @Parameter(description = "ID of the warehouse", required = true) @PathVariable Long warehouseId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by("date").descending() : Sort.by("date").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockOutResponseDto> stockOuts = stockOutService.getStockOutsByWarehouse(warehouseId, pageable);
        PagedResponse<StockOutResponseDto> pagedResponse = new PagedResponse<>(stockOuts);
        MyApiResponse<PagedResponse<StockOutResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-delivery-status/{statusId}")
    @Operation(summary = "Get stock out records by delivery status", description = "Retrieves all stock out records with a specific delivery status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockOutResponseDto>>> getStockOutsByDeliveryStatus(
            @Parameter(description = "ID of the delivery status", required = true) @PathVariable Long statusId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by("date").descending() : Sort.by("date").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockOutResponseDto> stockOuts = stockOutService.getStockOutsByDeliveryStatus(statusId, pageable);
        PagedResponse<StockOutResponseDto> pagedResponse = new PagedResponse<>(stockOuts);
        MyApiResponse<PagedResponse<StockOutResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update stock out record", description = "Updates an existing stock out record with validation")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out record updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Stock out record or referenced entities not found")
    })
    public ResponseEntity<MyApiResponse<StockOutResponseDto>> updateStockOut(
            @Parameter(description = "ID of the stock out record to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateStockOutDto updateStockOutDto) {
        StockOutResponseDto updatedStockOut = stockOutService.updateStockOut(id, updateStockOutDto);
        MyApiResponse<StockOutResponseDto> response = MyApiResponse.success("Stock out record updated successfully", updatedStockOut);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete stock out record", description = "Soft deletes a stock out record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out record deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Stock out record not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteStockOut(
            @Parameter(description = "ID of the stock out record to delete", required = true) @PathVariable Long id) {
        stockOutService.deleteStockOut(id);
        MyApiResponse<Object> response = MyApiResponse.success("Stock out record deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    // Enhanced IMS-specific endpoints for StockOut
    @GetMapping("/by-customer/{customerId}")
    @Operation(summary = "Get stock out records by customer", description = "Retrieves all stock out records for a specific customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockOutResponseDto>>> getStockOutsByCustomer(
            @Parameter(description = "ID of the customer", required = true) @PathVariable Long customerId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<StockOutResponseDto> stockOuts = stockOutService.getStockOutsByCustomer(customerId, pageable);
        PagedResponse<StockOutResponseDto> pagedResponse = new PagedResponse<>(stockOuts);
        MyApiResponse<PagedResponse<StockOutResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search stock out records", description = "Search stock out records by invoice number or customer name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock out records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockOutResponseDto>>> searchStockOuts(
            @Parameter(description = "Search term") @RequestParam String search,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<StockOutResponseDto> stockOuts = stockOutService.searchStockOuts(search, pageable);
        PagedResponse<StockOutResponseDto> pagedResponse = new PagedResponse<>(stockOuts);
        MyApiResponse<PagedResponse<StockOutResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pending-dispatch")
    @Operation(summary = "Get pending dispatch records", description = "Retrieves stock out records that are pending dispatch")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pending dispatch records retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockOutResponseDto>>> getPendingDispatchRecords(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<StockOutResponseDto> stockOuts = stockOutService.getPendingDispatchRecords(pageable);
        PagedResponse<StockOutResponseDto> pagedResponse = new PagedResponse<>(stockOuts);
        MyApiResponse<PagedResponse<StockOutResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/summary/monthly")
    @Operation(summary = "Get monthly stock out summary", description = "Retrieves monthly summary of stock out operations")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Monthly summary retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<Object>> getMonthlyStockOutSummary(
            @Parameter(description = "Number of months to analyze") @RequestParam(defaultValue = "12") int months) {
        Object summary = stockOutService.getMonthlyStockOutSummary(months);
        MyApiResponse<Object> response = MyApiResponse.success("Monthly summary retrieved successfully", summary);
        return ResponseEntity.ok(response);
    }
}
