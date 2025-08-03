package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.item.CreateItemDto;
import com.project.ims.dto.item.ItemResponseDto;
import com.project.ims.service.ItemService;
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
@RequestMapping("/api/items")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Item Management", description = "APIs for managing inventory items")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @PostMapping
    @Operation(summary = "Create a new item", description = "Creates a new item record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Item created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Item group not found")
    })
    public ResponseEntity<MyApiResponse<ItemResponseDto>> createItem(@Valid @RequestBody CreateItemDto createItemDto) {
        ItemResponseDto createdItem = itemService.createItem(createItemDto);
        MyApiResponse<ItemResponseDto> response = MyApiResponse.success("Item created successfully", createdItem);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get item by ID", description = "Retrieves an item by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item found"),
        @ApiResponse(responseCode = "404", description = "Item not found")
    })
    public ResponseEntity<MyApiResponse<ItemResponseDto>> getItemById(
            @Parameter(description = "ID of the item to retrieve", required = true)
            @PathVariable Long id) {
        ItemResponseDto item = itemService.getItemById(id);
        MyApiResponse<ItemResponseDto> response = MyApiResponse.success(item);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all items", description = "Retrieves all items with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<ItemResponseDto>>> getAllItems(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "itemId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for item name or model number") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ItemResponseDto> items;
        if (search != null && !search.trim().isEmpty()) {
            items = itemService.searchItems(search, pageable);
        } else {
            items = itemService.getAllItems(pageable);
        }

        PagedResponse<ItemResponseDto> pagedResponse = new PagedResponse<>(items);
        MyApiResponse<PagedResponse<ItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-group/{itemGroupId}")
    @Operation(summary = "Get items by item group", description = "Retrieves all items belonging to a specific item group")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<ItemResponseDto>>> getItemsByGroup(
            @Parameter(description = "ID of the item group", required = true) @PathVariable Long itemGroupId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "itemId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ItemResponseDto> items = itemService.getItemsByGroup(itemGroupId, pageable);
        PagedResponse<ItemResponseDto> pagedResponse = new PagedResponse<>(items);
        MyApiResponse<PagedResponse<ItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update item", description = "Updates an existing item record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Item or item group not found")
    })
    public ResponseEntity<MyApiResponse<ItemResponseDto>> updateItem(
            @Parameter(description = "ID of the item to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateItemDto updateItemDto) {
        ItemResponseDto updatedItem = itemService.updateItem(id, updateItemDto);
        MyApiResponse<ItemResponseDto> response = MyApiResponse.success("Item updated successfully", updatedItem);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete item", description = "Soft deletes an item record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Item not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteItem(
            @Parameter(description = "ID of the item to delete", required = true) @PathVariable Long id) {
        itemService.deleteItem(id);
        MyApiResponse<Object> response = MyApiResponse.success("Item deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    // Additional IMS-specific endpoints
    @GetMapping("/{id}/stock-summary")
    @Operation(summary = "Get item stock summary", description = "Retrieves stock summary for an item including total, available, and dispatched quantities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock summary retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Item not found")
    })
    public ResponseEntity<MyApiResponse<Object>> getItemStockSummary(
            @Parameter(description = "ID of the item", required = true) @PathVariable Long id) {
        Object stockSummary = itemService.getItemStockSummary(id);
        MyApiResponse<Object> response = MyApiResponse.success("Stock summary retrieved successfully", stockSummary);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock items", description = "Retrieves items that are below minimum stock level")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Low stock items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<ItemResponseDto>>> getLowStockItems(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ItemResponseDto> items = itemService.getLowStockItems(pageable);
        PagedResponse<ItemResponseDto> pagedResponse = new PagedResponse<>(items);
        MyApiResponse<PagedResponse<ItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/out-of-stock")
    @Operation(summary = "Get out of stock items", description = "Retrieves items that are completely out of stock")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Out of stock items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<ItemResponseDto>>> getOutOfStockItems(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ItemResponseDto> items = itemService.getOutOfStockItems(pageable);
        PagedResponse<ItemResponseDto> pagedResponse = new PagedResponse<>(items);
        MyApiResponse<PagedResponse<ItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending items", description = "Retrieves items with highest stock movement in specified period")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Trending items retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<ItemResponseDto>>> getTrendingItems(
            @Parameter(description = "Number of days to analyze") @RequestParam(defaultValue = "30") int days,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ItemResponseDto> items = itemService.getTrendingItems(days, pageable);
        PagedResponse<ItemResponseDto> pagedResponse = new PagedResponse<>(items);
        MyApiResponse<PagedResponse<ItemResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }
}
