package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.itemgroup.CreateItemGroupDto;
import com.project.ims.dto.itemgroup.ItemGroupResponseDto;
import com.project.ims.service.ItemGroupService;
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
@RequestMapping("/api/item-groups")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Item Group Management", description = "APIs for managing item groups/categories")
public class ItemGroupController {

    @Autowired
    private ItemGroupService itemGroupService;

    @PostMapping
    @Operation(summary = "Create a new item group", description = "Creates a new item group record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Item group created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Item group with same name already exists")
    })
    public ResponseEntity<MyApiResponse<ItemGroupResponseDto>> createItemGroup(@Valid @RequestBody CreateItemGroupDto createItemGroupDto) {
        ItemGroupResponseDto createdItemGroup = itemGroupService.createItemGroup(createItemGroupDto);
        MyApiResponse<ItemGroupResponseDto> response = MyApiResponse.success("Item group created successfully", createdItemGroup);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get item group by ID", description = "Retrieves an item group by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item group found"),
        @ApiResponse(responseCode = "404", description = "Item group not found")
    })
    public ResponseEntity<MyApiResponse<ItemGroupResponseDto>> getItemGroupById(
            @Parameter(description = "ID of the item group to retrieve", required = true)
            @PathVariable Long id) {
        ItemGroupResponseDto itemGroup = itemGroupService.getItemGroupById(id);
        MyApiResponse<ItemGroupResponseDto> response = MyApiResponse.success(itemGroup);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all item groups", description = "Retrieves all item groups with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item groups retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<ItemGroupResponseDto>>> getAllItemGroups(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "itemGroupId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for item group name") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ItemGroupResponseDto> itemGroups;
        if (search != null && !search.trim().isEmpty()) {
            itemGroups = itemGroupService.searchItemGroups(search, pageable);
        } else {
            itemGroups = itemGroupService.getAllItemGroups(pageable);
        }

        PagedResponse<ItemGroupResponseDto> pagedResponse = new PagedResponse<>(itemGroups);
        MyApiResponse<PagedResponse<ItemGroupResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update item group", description = "Updates an existing item group record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item group updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Item group not found"),
        @ApiResponse(responseCode = "409", description = "Item group with same name already exists")
    })
    public ResponseEntity<MyApiResponse<ItemGroupResponseDto>> updateItemGroup(
            @Parameter(description = "ID of the item group to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateItemGroupDto updateItemGroupDto) {
        ItemGroupResponseDto updatedItemGroup = itemGroupService.updateItemGroup(id, updateItemGroupDto);
        MyApiResponse<ItemGroupResponseDto> response = MyApiResponse.success("Item group updated successfully", updatedItemGroup);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete item group", description = "Soft deletes an item group record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item group deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Item group not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteItemGroup(
            @Parameter(description = "ID of the item group to delete", required = true) @PathVariable Long id) {
        itemGroupService.deleteItemGroup(id);
        MyApiResponse<Object> response = MyApiResponse.success("Item group deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
