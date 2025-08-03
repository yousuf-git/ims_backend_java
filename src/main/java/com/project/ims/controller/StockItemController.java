package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.stockitem.CreateStockItemDto;
import com.project.ims.dto.stockitem.StockItemResponseDto;
import com.project.ims.service.StockItemService;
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
@RequestMapping("/api/stock-items")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Stock Item Management", description = "APIs for managing individual items with serial number tracking")
public class StockItemController {

    @Autowired
    private StockItemService stockItemService;

    @PostMapping
    @Operation(summary = "Create new stock item", description = "Creates a new stock item with serial number tracking")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Stock item created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Referenced entities not found"),
        @ApiResponse(responseCode = "409", description = "Serial number already exists")
    })
    public ResponseEntity<MyApiResponse<StockItemResponseDto>> createStockItem(@Valid @RequestBody CreateStockItemDto createStockItemDto) {
        StockItemResponseDto createdStockItem = stockItemService.createStockItem(createStockItemDto);
        MyApiResponse<StockItemResponseDto> response = MyApiResponse.success("Stock item created successfully", createdStockItem);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock item by ID", description = "Retrieves a stock item by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock item found"),
        @ApiResponse(responseCode = "404", description = "Stock item not found")
    })
    public ResponseEntity<MyApiResponse<StockItemResponseDto>> getStockItemById(
            @Parameter(description = "ID of the stock item to retrieve", required = true)
            @PathVariable Long id) {
        StockItemResponseDto stockItem = stockItemService.getStockItemById(id);
        MyApiResponse<StockItemResponseDto> response = MyApiResponse.success(stockItem);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-serial/{serialNo}")
    @Operation(summary = "Get stock item by serial number", description = "Retrieves a stock item by its serial number")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock item found"),
        @ApiResponse(responseCode = "404", description = "Stock item not found")
    })
    public ResponseEntity<MyApiResponse<StockItemResponseDto>> getStockItemBySerialNo(
            @Parameter(description = "Serial number of the stock item", required = true)
            @PathVariable String serialNo) {
        StockItemResponseDto stockItem = stockItemService.getStockItemBySerialNo(serialNo);
        MyApiResponse<StockItemResponseDto> response = MyApiResponse.success(stockItem);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all stock items", description = "Retrieves all stock items with pagination and sorting")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockItemResponseDto>>> getAllStockItems(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "stockItemId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockItemResponseDto> stockItems = stockItemService.getAllStockItems(pageable);
        PagedResponse<StockItemResponseDto> pagedResponse = new PagedResponse<>(stockItems);
        MyApiResponse<PagedResponse<StockItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-item/{itemId}")
    @Operation(summary = "Get stock items by item", description = "Retrieves all stock items for a specific item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockItemResponseDto>>> getStockItemsByItem(
            @Parameter(description = "ID of the item", required = true) @PathVariable Long itemId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by("createdAt").descending() : Sort.by("createdAt").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockItemResponseDto> stockItems = stockItemService.getStockItemsByItem(itemId, pageable);
        PagedResponse<StockItemResponseDto> pagedResponse = new PagedResponse<>(stockItems);
        MyApiResponse<PagedResponse<StockItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/available")
    @Operation(summary = "Get available stock items", description = "Retrieves stock items that are currently in stock (not dispatched)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Available stock items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockItemResponseDto>>> getAvailableStockItems(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by("createdAt").descending() : Sort.by("createdAt").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StockItemResponseDto> stockItems = stockItemService.getAvailableStockItems(pageable);
        PagedResponse<StockItemResponseDto> pagedResponse = new PagedResponse<>(stockItems);
        MyApiResponse<PagedResponse<StockItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update stock item", description = "Updates an existing stock item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock item updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Stock item or referenced entities not found"),
        @ApiResponse(responseCode = "409", description = "Serial number already exists")
    })
    public ResponseEntity<MyApiResponse<StockItemResponseDto>> updateStockItem(
            @Parameter(description = "ID of the stock item to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateStockItemDto updateStockItemDto) {
        StockItemResponseDto updatedStockItem = stockItemService.updateStockItem(id, updateStockItemDto);
        MyApiResponse<StockItemResponseDto> response = MyApiResponse.success("Stock item updated successfully", updatedStockItem);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete stock item", description = "Soft deletes a stock item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock item deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Stock item not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteStockItem(
            @Parameter(description = "ID of the stock item to delete", required = true) @PathVariable Long id) {
        stockItemService.deleteStockItem(id);
        MyApiResponse<Object> response = MyApiResponse.success("Stock item deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    // Enhanced IMS-specific endpoints
    @GetMapping("/search")
    @Operation(summary = "Search stock items", description = "Search stock items by serial number or item details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockItemResponseDto>>> searchStockItems(
            @Parameter(description = "Search term") @RequestParam String search,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<StockItemResponseDto> stockItems = stockItemService.searchStockItems(search, pageable);
        PagedResponse<StockItemResponseDto> pagedResponse = new PagedResponse<>(stockItems);
        MyApiResponse<PagedResponse<StockItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{serialNo}")
    @Operation(summary = "Get stock item history", description = "Retrieves complete movement history of a stock item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock item history retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Stock item not found")
    })
    public ResponseEntity<MyApiResponse<Object>> getStockItemHistory(
            @Parameter(description = "Serial number of the stock item", required = true) @PathVariable String serialNo) {
        Object history = stockItemService.getStockItemHistory(serialNo);
        MyApiResponse<Object> response = MyApiResponse.success("Stock item history retrieved successfully", history);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/bulk-dispatch")
    @Operation(summary = "Bulk dispatch stock items", description = "Dispatch multiple stock items in a single operation")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock items dispatched successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Some stock items not found")
    })
    public ResponseEntity<MyApiResponse<Object>> bulkDispatchStockItems(
            @RequestBody Object bulkDispatchDto) {
        Object result = stockItemService.bulkDispatchStockItems(bulkDispatchDto);
        MyApiResponse<Object> response = MyApiResponse.success("Stock items dispatched successfully", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/warehouse/{warehouseId}/available")
    @Operation(summary = "Get available stock items by warehouse", description = "Retrieves available stock items in a specific warehouse")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Available stock items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<StockItemResponseDto>>> getAvailableStockItemsByWarehouse(
            @Parameter(description = "ID of the warehouse", required = true) @PathVariable Long warehouseId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<StockItemResponseDto> stockItems = stockItemService.getAvailableStockItemsByWarehouse(warehouseId, pageable);
        PagedResponse<StockItemResponseDto> pagedResponse = new PagedResponse<>(stockItems);
        MyApiResponse<PagedResponse<StockItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }
}
